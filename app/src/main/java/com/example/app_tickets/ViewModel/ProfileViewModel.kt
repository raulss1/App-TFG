package com.example.app_tickets.ViewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Model.UserData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ProfileViewModel(private val repository: HttpRepository) : ViewModel() {

    val userData: StateFlow<UserData?> = repository.currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun getUserInfo(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getUserInfo()
                
                if (response.isSuccessful) {
                    val user = response.body()
                } else {
                    val code = response.code()
                    if (code == 401) {
                        Toast.makeText(context, "Sesión expirada", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Error del servidor ($code)", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "No hay conexión con el servidor", Toast.LENGTH_SHORT).show()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfile(firstName: String, lastName: String, username: String, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.updateProfileInfo(username, firstName, lastName)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Error al actualizar datos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error de conexión", Toast.LENGTH_SHORT).show()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfileImage(file: File, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
                val response = repository.updateProfilePicture(body)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Imagen actualizada", Toast.LENGTH_SHORT).show()
                    getUserInfo(context)
                }
            } catch (e: Exception) {
                Log.e("DEBUG_PERFIL", "Error al subir imagen: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.logout()
                if (response.isSuccessful) {
                    Log.d("DEBUG_PERFIL", "Cerrando sesión...")
                    onSuccess()
                }
            } catch (e: Exception) {
                Log.e("DEBUG_PERFIL", "Error al cerrar sesión: ${e.message}")
            }
        }
    }
}
