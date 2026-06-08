package com.example.app_tickets.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_tickets.Model.HttpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val usernameInput: String = "",
    val passwordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false
)

class LoginViewModel(
    private val repository: HttpRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()


    fun onUsernameChange(newValue: String) {
        _uiState.update { it.copy(usernameInput = newValue, errorMessage = null) }
    }

    fun onPasswordChange(newValue: String) {
        _uiState.update { it.copy(passwordInput = newValue, errorMessage = null) }
    }

    fun login() {
        val currentUsername = _uiState.value.usernameInput
        val currentPassword = _uiState.value.passwordInput

        if (currentUsername.isBlank() || currentPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, rellena todos los campos") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val response = repository.login(currentUsername, currentPassword)

                if (response.isSuccessful && response.body()?.user != null) {
                    _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
                } else {
                    val errorBodyString = response.errorBody()?.string() ?: ""

                    val specificError = when {
                        errorBodyString.contains("not verified", ignoreCase = true) ->
                            "La cuenta no ha sido verificada."
                        else ->
                            "Usuario o contraseña incorrectos"
                    }

                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = specificError)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Error de conexión: verifica tu internet o que el servidor esté encendido")
                }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { LoginUiState() }
    }
}