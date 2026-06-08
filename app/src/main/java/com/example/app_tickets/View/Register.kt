package com.example.app_tickets.View

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_tickets.ViewModel.RegisterUiState
import com.example.app_tickets.ViewModel.RegisterViewModel

@Composable
fun RegisterScreen(viewModel: RegisterViewModel, onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF4D0069), Color(0xFF0E0019))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (uiState.isRegisterSuccessful) {
            RegisterSuccessCard(
                email = uiState.emailInput,
                onGoToLogin = {
                    viewModel.resetState()
                    onBackToLogin()
                }
            )
        } else {
            RegisterFormCard(
                uiState = uiState,
                viewModel = viewModel,
                onBackToLogin = onBackToLogin
            )
        }
    }
}

@Composable
fun RegisterSuccessCard(email: String, onGoToLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Email,
            contentDescription = null,
            tint = BrandCyan,
            modifier = Modifier
                .size(80.dp)
                .padding(bottom = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¡Revisa tu bandeja de entrada!",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Hemos enviado un enlace de confirmación a",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = email,
            color = BrandCyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Haz clic en el enlace para activar tu cuenta. No olvides revisar la carpeta de Spam.",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onGoToLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandCyan,
                contentColor = BgDark
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Ir a Iniciar Sesión", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RegisterFormCard(
    uiState: RegisterUiState,
    viewModel: RegisterViewModel,
    onBackToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DataTicket",
            color = BrandCyan,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        Text(
            text = "Empieza tu experiencia de usuario creando una nueva cuenta",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        CustomStyledTextField(
            value = uiState.usernameInput,
            onValueChange = { viewModel.onUsernameChange(it) },
            placeholder = "Nombre de usuario o Email",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomStyledTextField(
            value = uiState.firstNameInput,
            onValueChange = { viewModel.onFirsNameChange(it) },
            placeholder = "Nombre",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomStyledTextField(
            value = uiState.lastNameInput,
            onValueChange = { viewModel.onLastNameChange(it) },
            placeholder = "Apellidos",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomStyledTextField(
            value = uiState.emailInput,
            onValueChange = { viewModel.onEmailChange(it) },
            placeholder = "Email",
            leadingIcon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomStyledTextField(
            value = uiState.passwordInput,
            onValueChange = { viewModel.onPasswordChange(it) },
            placeholder = "Contraseña",
            leadingIcon = Icons.Default.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomStyledTextField(
            value = uiState.confirmPasswordInput,
            onValueChange = { viewModel.onConfirmPasswordChange(it) },
            placeholder = "Confirma la contraseña",
            leadingIcon = Icons.Default.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Mensaje de Error
        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(color = BrandCyan)
        } else {
            Button(
                onClick = { viewModel.register() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandCyan,
                    contentColor = BgDark
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Regístrate", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer
        Row {
            Text("¿Ya tienes cuenta? ", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            Text(
                text = "Has Login aquí",
                color = BrandCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable{onBackToLogin()}
            )
        }
    }
}