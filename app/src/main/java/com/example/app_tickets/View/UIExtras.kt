package com.example.app_tickets.View

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

val BrandCyan = Color(0xFF00F2FF)
val BgDark = Color(0xFF10002B)
val BgPurple = Color(0xFF240046)
val BorderColor = Color(0xFFFFFFFF).copy(alpha = 0.1f)
val InputBg = Color(0xFFFFFFFF).copy(alpha = 0.05f)
val BrandGreen = Color(0xFF19FF34)
val CardBg = Color(0xFFFFFFFF).copy(alpha = 0.05f)

@Composable
fun CustomStyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.3f)) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(alpha = 0.1f),
            unfocusedContainerColor = InputBg,
            focusedBorderColor = BrandCyan,
            unfocusedBorderColor = BorderColor,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = BrandCyan
        )
    )
}