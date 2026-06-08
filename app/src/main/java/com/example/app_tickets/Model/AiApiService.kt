package com.example.app_tickets.Model

import com.example.app_tickets.Model.TicketResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface AiApiService {
    @Multipart
    @POST("predict/")
    suspend fun predictTicket(
        @Part file: MultipartBody.Part
    ): retrofit2.Response<TicketResponse>
}