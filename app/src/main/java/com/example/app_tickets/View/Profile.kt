package com.example.app_tickets.View

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.app_tickets.ViewModel.ProfileViewModel
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit
) {
    val userData by viewModel.userData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }

    LaunchedEffect(userData) {
        userData?.let {
            if (firstName.isEmpty()) firstName = it.firstName
            if (lastName.isEmpty()) lastName = it.lastName
            if (username.isEmpty()) username = it.username
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getUserInfo(context)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val file = uriToFile(context, it)
            file?.let { viewModel.updateProfileImage(it, context) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = listOf(Color(0xFF4D0069), Color(0xFF0E0019))))
            .padding(16.dp)
    ) {
        if (isLoading && userData == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandCyan)
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    border = borderModifier()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Avatar Section
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = rememberAsyncImagePainter(userData?.profile?.image ?: "https://via.placeholder.com/150"),
                                contentDescription = null,
                                modifier = Modifier.size(120.dp).clip(CircleShape).border(3.dp, BrandCyan, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier.size(36.dp).background(BrandCyan, CircleShape).clickable { launcher.launch("image/*") }.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PhotoCamera, null, tint = Color(0xFF0E0019), modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(userData?.username ?: "Cargando...", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        
                        Surface(
                            color = BrandCyan.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                text = userData?.profile?.role?.uppercase() ?: "USUARIO",
                                color = BrandCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        ProfileFormField("Nombre", firstName, { firstName = it }, Icons.Default.Person)
                        Spacer(modifier = Modifier.height(16.dp))
                        ProfileFormField("Apellidos", lastName, { lastName = it }, Icons.Default.Person)
                        Spacer(modifier = Modifier.height(16.dp))
                        ProfileFormField("Nombre de Usuario", username, { username = it }, Icons.Default.AccountCircle)
                        Spacer(modifier = Modifier.height(16.dp))
                        ProfileFormField("Correo Electrónico", userData?.email ?: "", {}, Icons.Default.Email, readOnly = true)

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { viewModel.updateProfile(firstName, lastName, username, context) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Guardar Cambios", color = Color(0xFF0E0019), fontWeight = FontWeight.Bold)
                        }

                        Divider(modifier = Modifier.padding(vertical = 24.dp), color = Color.White.copy(alpha = 0.1f))

                        OutlinedButton(
                            onClick = { viewModel.logout(onLogout) },
                            modifier = Modifier.align(Alignment.End),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444))
                        ) {
                            Icon(Icons.Default.ExitToApp, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar Sesión")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileFormField(label: String, value: String, onValueChange: (String) -> Unit, icon: androidx.compose.ui.graphics.vector.ImageVector, readOnly: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            readOnly = readOnly,
            leadingIcon = { Icon(icon, null, tint = Color.White.copy(alpha = 0.5f)) },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                focusedBorderColor = BrandCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

private fun borderModifier() = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))

private fun uriToFile(context: android.content.Context, uri: Uri): File? {
    val contentResolver = context.contentResolver
    val fileName = getFileName(context, uri) ?: "temp_image"
    val file = File(context.cacheDir, fileName)
    try {
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    } catch (e: Exception) { return null }
}

private fun getFileName(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor.use { if (it != null && it.moveToFirst()) {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index != -1) result = it.getString(index)
        } }
    }
    if (result == null) {
        result = uri.path?.substringAfterLast('/')
    }
    return result
}
