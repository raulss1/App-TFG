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

class TicketInfoViewModel(private val repository: HttpRepository): ViewModel() {

    private val _ticketInfo = MutableStateFlow<Ticket>(Ticket(null, null, null, null,null,null,null,null,null))
    val ticketInfo = _ticketInfo.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun getTicketInfo(uuid: String){
        _isLoading.value = false
        _ticketInfo.value = repository.getTicketFromCache(uuid)!!
    }

    fun deleteTicket(uuid: String, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteUserTicket(uuid)
                Toast.makeText(context, "Ticket eliminado con éxito", Toast.LENGTH_SHORT).show()
                onSuccess()
            } catch (e: Exception) {
                Toast.makeText(context, "Ha habido un error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveChanges(uuid: String, ticket: Ticket, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = repository.updateTicketInfo(uuid, ticket)

                if (response.isSuccessful) {
                    Toast.makeText(context, "Guardado correctamente", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Error al guardar en el servidor", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }
}