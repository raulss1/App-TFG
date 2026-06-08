package com.example.app_tickets.View

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.app_tickets.Model.Ticket
import com.example.app_tickets.ViewModel.UploadTicketViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bytes = inputStream.readBytes()
        inputStream.close()
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        MultipartBody.Part.createFormData("file", "ticket.jpg", requestBody)
    } catch (e: Exception) { null }
}

fun sanitizeNumber(input: String?): String? {
    if (input.isNullOrBlank()) return null
    return input.replace(",", ".").replace(Regex("[^0-9.]"), "")
}

fun sanitizeDate(input: String?): String? {
    if (input.isNullOrBlank()) return null

    val regex = Regex("""(\d{1,2})/(\d{1,2})/(\d{4})(?:[- ](\d{2}:\d{2}:\d{2}))?""")
    val match = regex.find(input)

    if (match != null) {
        val day = match.groupValues[1].padStart(2, '0')
        val month = match.groupValues[2].padStart(2, '0')
        val year = match.groupValues[3]

        return "$year-$month-$day"
    }

    return input.trim()
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UploadTicketScreen(viewModel: UploadTicketViewModel) {
    val isLoading by viewModel.isLoading.collectAsState()
    val ticketResult by viewModel.ticketData.collectAsState()
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    val bgGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4D0069), Color(0xFF0E0019))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(24.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (ticketResult != null) {
                        IconButton(onClick = {
                            viewModel.clearTicket()
                            selectedImageUri = null
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                        }
                    }
                    Text(
                        text = if (ticketResult != null) "Ticket Procesado" else "Subir Nuevo Ticket",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        ),
                        modifier = Modifier
                            .drawBehind {
                                drawLine(
                                    color = BrandCyan,
                                    start = Offset(0f, 0f),
                                    end = Offset(0f, size.height),
                                    strokeWidth = 8f
                                )
                            }
                            .padding(start = 16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(30.dp))
            }

            when {
                isLoading -> item { LoadingState() }
                ticketResult != null -> item {
                    TicketResultEditableCard(
                        ticket = ticketResult!!,
                        context = context,
                        viewModel = viewModel,
                        onDelete = {
                            viewModel.clearTicket()
                            selectedImageUri = null
                        },
                        onSaveSuccess = {
                            viewModel.clearTicket()
                            selectedImageUri = null
                        }
                    )
                }
                else -> item {
                    UploadCard(
                        selectedImageUri = selectedImageUri,
                        onFileSelected = { selectedImageUri = it },
                        onUpload = {
                            selectedImageUri?.let { uri ->
                                val part = uriToMultipart(context, uri)
                                if (part != null) viewModel.uploadTicket(part, context)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UploadCard(
    selectedImageUri: Uri?,
    onFileSelected: (Uri) -> Unit,
    onUpload: () -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onFileSelected(it) } }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(64.dp)
                    )
                    Text("Haz clic para seleccionar tu ticket", color = Color.White)
                    Text("Soporta: JPG, PNG, WEBP", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            } else {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxHeight(0.8f)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }

        Button(
            onClick = onUpload,
            enabled = selectedImageUri != null,
            modifier = Modifier.fillMaxWidth().height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Procesar con IA", fontWeight = FontWeight.Bold, color = Color(0xFF0E0019))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Send, contentDescription = null, tint = Color(0xFF0E0019))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TicketResultEditableCard(
    ticket: Ticket,
    context: Context,
    viewModel: UploadTicketViewModel,
    onDelete: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    var isImageZoomed by remember { mutableStateOf(false) }

    var companyName by remember(ticket) { mutableStateOf(ticket.companyName ?: "") }
    var total by remember(ticket) { mutableStateOf(ticket.total ?: "") }
    var date by remember(ticket) { mutableStateOf(sanitizeDate(ticket.date) ?: "") }
    var cif by remember(ticket) { mutableStateOf(ticket.cif ?: "") }
    var invoiceNumber by remember(ticket) { mutableStateOf(ticket.invoiceNumber ?: "") }
    var igic by remember(ticket) { mutableStateOf(ticket.igic ?: "") }
    var baseAmount by remember(ticket) { mutableStateOf(ticket.baseAmount ?: "") }

    val imageUrl = ticket.image ?: ""
    val isNetworkUrl = imageUrl.startsWith("http") // Comprobamos si es un enlace
    val decodedBitmap = if (!isNetworkUrl) rememberBase64Bitmap(imageUrl) else null

    val isSaving by viewModel.isSaving.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        val cleanTotal = sanitizeNumber(total)
                        val cleanIgic = sanitizeNumber(igic)
                        val cleanBaseAmount = sanitizeNumber(baseAmount)
                        val cleanDate = sanitizeDate(date)
                        val rawImage = ticket.image ?: ""
                        val formattedImage = when {
                            rawImage.startsWith("data:image") -> rawImage
                            rawImage.startsWith("iVBORw0KGgo") -> "data:image/png;base64,$rawImage"
                            rawImage.startsWith("/9j/") -> "data:image/jpeg;base64,$rawImage"
                            else -> "data:image/jpeg;base64,$rawImage"
                        }

                        val finalTicket = ticket.copy(
                            companyName = companyName,
                            total = cleanTotal,
                            date = cleanDate,
                            cif = cif,
                            invoiceNumber = invoiceNumber,
                            igic = cleanIgic,
                            baseAmount = cleanBaseAmount,
                            image = formattedImage
                        )
                        viewModel.saveTicketToDatabase(finalTicket, context) {
                            onSaveSuccess()
                        }
                    },
                    enabled = !isSaving,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2596be)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = BrandGreen, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSaving) "Guardando..." else "Guardar", fontSize = 9.5.sp)
                }

                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF3B30)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF3B30)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Borrar", fontSize = 10.sp)
                }

                OutlinedButton(
                    onClick = {
                        val updatedTicket = ticket.copy(
                            companyName = companyName, total = total, date = date,
                            cif = cif, invoiceNumber = invoiceNumber, igic = igic, baseAmount = baseAmount
                        )
                        exportToExcel(context, listOf(updatedTicket))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandGreen),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Excel", fontSize = 10.sp)
                }
            }

            Divider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(20.dp))

            TextLabelCard("Empresa:")
            CustomStyledTextField(value = companyName, onValueChange = { companyName = it }, placeholder = "No detectado", leadingIcon = Icons.Default.Business)
            Spacer(modifier = Modifier.height(12.dp))

            TextLabelCard("Total:")
            CustomStyledTextField(value = total, onValueChange = { total = it }, placeholder = "0.00", leadingIcon = Icons.Default.Euro)
            Spacer(modifier = Modifier.height(12.dp))

            TextLabelCard("Fecha:")
            CustomStyledTextField(value = date, onValueChange = { date = it }, placeholder = "YYYY-MM-DD", leadingIcon = Icons.Default.DateRange)
            Spacer(modifier = Modifier.height(12.dp))

            TextLabelCard("CIF:")
            CustomStyledTextField(value = cif, onValueChange = { cif = it }, placeholder = "No detectado", leadingIcon = Icons.Default.Description)
            Spacer(modifier = Modifier.height(12.dp))

            TextLabelCard("Nº Factura:")
            CustomStyledTextField(value = invoiceNumber, onValueChange = { invoiceNumber = it }, placeholder = "No detectado", leadingIcon = Icons.Default.Numbers)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    TextLabelCard("Impuesto:")
                    CustomStyledTextField(value = igic, onValueChange = { igic = it }, placeholder = "0.00", leadingIcon = Icons.Default.Euro)
                }
                Column(modifier = Modifier.weight(1f)) {
                    TextLabelCard("Base Imp.:")
                    CustomStyledTextField(value = baseAmount, onValueChange = { baseAmount = it }, placeholder = "0.00", leadingIcon = Icons.Default.Euro)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            if (isNetworkUrl || decodedBitmap != null) {
                TextLabelCard("Imagen Analizada")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, BrandCyan, RoundedCornerShape(8.dp))
                        .clickable { isImageZoomed = true }
                ) {
                    if (isNetworkUrl) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Ticket Analizado",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (decodedBitmap != null) {
                        Image(
                            bitmap = decodedBitmap,
                            contentDescription = "Ticket Analizado",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    if (isImageZoomed && decodedBitmap != null) {
        Dialog(
            onDismissRequest = { isImageZoomed = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { isImageZoomed = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.9f)
                        .clickable(enabled = false) {}
                ) {
                    Image(
                        bitmap = decodedBitmap,
                        contentDescription = "Zoomed Ticket",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                    IconButton(
                        onClick = { isImageZoomed = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-10).dp)
                            .background(Color(0xFFFF3B30), shape = RoundedCornerShape(50))
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun TextLabelCard(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun rememberBase64Bitmap(base64String: String?): ImageBitmap? {
    return remember(base64String) {
        try {
            if (base64String.isNullOrEmpty()) return@remember null
            val bytes = Base64.decode(base64String, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (e: Exception) { null }
    }
}

@Composable
fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = BrandCyan)
    }
}