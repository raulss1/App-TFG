package com.example.app_tickets.ViewModel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Model.RegisterBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val usernameInput: String = "",
    val firstNameInput: String = "",
    val lastNameInput: String = "",
    val emailInput: String = "",
    val passwordInput: String = "",
    val confirmPasswordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegisterSuccessful: Boolean = false
)

class RegisterViewModel(private val repository: HttpRepository): ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(newValue: String) {
        _uiState.update { it.copy(usernameInput = newValue, errorMessage = null) }
    }

    fun onFirsNameChange(newValue: String){
        _uiState.update { it.copy(firstNameInput = newValue, errorMessage = null) }
    }

    fun onLastNameChange(newValue: String){
        _uiState.update { it.copy(lastNameInput = newValue, errorMessage = null) }
    }

    fun onEmailChange(newValue: String){
        _uiState.update { it.copy(emailInput = newValue, errorMessage = null) }
    }

    fun onPasswordChange(newValue: String) {
        _uiState.update { it.copy(passwordInput = newValue, errorMessage = null) }
    }

    fun onConfirmPasswordChange(newValue: String) {
        _uiState.update { it.copy(confirmPasswordInput = newValue, errorMessage = null) }
    }

    fun register(){
        val currentUsername = _uiState.value.usernameInput
        val currentFirstName = _uiState.value.firstNameInput
        val currentLastName = _uiState.value.lastNameInput
        val currentEmail = _uiState.value.emailInput
        val currentPassword = _uiState.value.passwordInput
        val currentConfirmPassword = _uiState.value.confirmPasswordInput

        if (currentUsername.isBlank() || currentFirstName.isBlank() || currentLastName.isBlank() ||
            currentEmail.isBlank() || currentPassword.isBlank() || currentConfirmPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, rellena todos los campos.") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(currentEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "El formato del correo electrónico no es válido.") }
            return
        }

        if (currentPassword != currentConfirmPassword) {
            _uiState.update { it.copy(errorMessage = "Las contraseñas no coinciden.") }
            return
        }

        if (currentPassword.length < 8) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val response = repository.register(RegisterBody(
                    currentUsername, currentFirstName, currentLastName, currentEmail, currentPassword, currentConfirmPassword
                ))

                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isRegisterSuccessful = true) }
                } else {
                    val errorBodyString = response.errorBody()?.string() ?: ""

                    val specificError = when {
                        errorBodyString.contains("username already exists", ignoreCase = true) ->
                            "Este nombre de usuario ya está en uso."
                        errorBodyString.contains("email", ignoreCase = true) ->
                            "Este correo electrónico ya está registrado."
                        errorBodyString.contains("too common", ignoreCase = true) ->
                            "La contraseña es muy común, elija otra más segura"
                        errorBodyString.contains("entirely numeric", ignoreCase = true) ->
                            "La contraseña no puede ser unicamente numeros"
                        errorBodyString.contains("too similar to the username", ignoreCase = true) ->
                            "La contraseña no puede contener información del username"
                        else ->
                            "Algo ha salido mal, comprueba que los datos son correctos."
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
        _uiState.update { RegisterUiState() }
    }
}