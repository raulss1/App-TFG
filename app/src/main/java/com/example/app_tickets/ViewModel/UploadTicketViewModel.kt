package com.example.app_tickets.ViewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Model.Ticket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class UploadTicketViewModel(private val repository: HttpRepository): ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _ticketData = MutableStateFlow<Ticket?>(null)
    val ticketData: StateFlow<Ticket?> = _ticketData.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun uploadTicket(file: MultipartBody.Part, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getTicketInfo(file)
                if (response.isSuccessful) {
                    val ticketResponse = response.body()
                    _ticketData.value = ticketResponse?.data?.copy(
                        image = ticketResponse.annotatedImage
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Excepción: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveTicketToDatabase(ticket: Ticket, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val response = repository.createTicket(ticket)
                if (response.isSuccessful) {
                    Toast.makeText(context, "Ticket guardado en DB con UUID: ${response.body()?.uuid}",
                        Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Error al guardar: ${response.errorBody()?.string()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Excepción al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearTicket() {
        _ticketData.value = null
    }
}