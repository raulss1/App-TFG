package com.example.app_tickets.Client

import com.example.app_tickets.Model.AiApiService
import com.example.app_tickets.Model.ApiService
import okhttp3.JavaNetCookieJar
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val cookieManager = CookieManager().apply {
        setCookiePolicy(CookiePolicy.ACCEPT_ALL)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val tokenAuthenticator = object : okhttp3.Authenticator {
        override fun authenticate(route: Route?, response: okhttp3.Response): Request? {
            // Evitamos un bucle infinito si el propio endpoint de refresh da 401
            if (response.request.url.encodedPath.contains("token/refresh")) {
                return null
            }

            val jsonMediaType = "application/json; charset=utf-8".toMediaTypeOrNull()

            val refreshRequest = Request.Builder()
                .url("http://10.0.2.2:8000/api/authentication/token/refresh/")
                .post("{}".toRequestBody(jsonMediaType)) // Body vacío, asumiendo que el refresh token viaja en las cookies
                .header("X-CSRFToken", getCsrfToken())
                .build()

            try {
                val refreshClient = OkHttpClient.Builder()
                    .cookieJar(JavaNetCookieJar(cookieManager))
                    .build()

                val refreshResponse = refreshClient.newCall(refreshRequest).execute()

                if (refreshResponse.isSuccessful) {
                    refreshResponse.close()
                    return response.request.newBuilder().build()
                } else {
                    refreshResponse.close()
                    return null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
        }
    }

    private val djangoHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(JavaNetCookieJar(cookieManager))
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val original = chain.request()
                val request = if (original.method in listOf("POST", "PUT", "PATCH", "DELETE")) {
                    val csrf = getCsrfToken()
                    original.newBuilder()
                        .header("X-CSRFToken", csrf)
                        .build()
                } else original
                chain.proceed(request)
            }
            .authenticator(tokenAuthenticator)
            .build()
    }

    private val aiHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS) // La IA puede tardar en pensar
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val djangoRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8000/api/") // IP correcta del emulador
            .client(djangoHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val aiRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8002/") // IP del túnel
            .client(aiHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        djangoRetrofit.create(ApiService::class.java)
    }

    val aiApiService: AiApiService by lazy {
        aiRetrofit.create(AiApiService::class.java)
    }

    suspend fun initializeCsrf() {
        try {
            apiService.getCsrf()
        } catch (e: Exception) { }
    }

    fun getCsrfToken(): String {
        return cookieManager.cookieStore.cookies
            .find { it.name == "csrftoken" }
            ?.value ?: ""
    }
}