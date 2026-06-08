package com.example.app_tickets.View

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Model.Ticket
import com.example.app_tickets.ViewModel.TicketInfoViewModel
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TicketInfoScreen(
    viewModel: TicketInfoViewModel,
    onBack: () -> Unit
) {
    val ticket by viewModel.ticketInfo.collectAsState()
    var isImageZoomed by remember { mutableStateOf(false) }
    val context = LocalContext.current

    var companyName by remember(ticket) { mutableStateOf(ticket.companyName ?: "") }
    var total by remember(ticket) { mutableStateOf(ticket.total ?: "") }
    var date by remember(ticket) { mutableStateOf(ticket.date ?: "") }
    var cif by remember(ticket) { mutableStateOf(ticket.cif ?: "") }
    var invoiceNumber by remember(ticket) { mutableStateOf(ticket.invoiceNumber ?: "") }
    var igic by remember(ticket) { mutableStateOf(ticket.igic ?: "") }
    var baseAmount by remember(ticket) { mutableStateOf(ticket.baseAmount ?: "") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgPurple, BgDark)))
            .padding(16.dp)
    ) {
        if (ticket == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = BrandCyan)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Cargando Ticket...", color = Color.White.copy(alpha = 0.6f))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically, // Centra verticalmente icono y texto
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            IconButton(
                                onClick = { onBack() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Ticket Cargado",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ticket.let { currentTicket ->
                                        val updatedTicket = currentTicket.copy(
                                            companyName = companyName,
                                            total = total,
                                            date = date,
                                            cif = cif,
                                            invoiceNumber = invoiceNumber,
                                            igic = igic,
                                            baseAmount = baseAmount,
                                            image = null
                                        )

                                        viewModel.saveChanges(
                                            uuid = currentTicket.uuid!!,
                                            ticket = updatedTicket,
                                            context = context,
                                            onSuccess = onBack
                                        )
                                    }
                                },
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2596be)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Guardar", fontSize = 10.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    ticket.uuid?.let { uuid ->
                                        viewModel.deleteTicket(uuid = uuid, context, onSuccess = {
                                            onBack()
                                        })
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF3B30)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF3B30)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Borrar", fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = { exportToExcel(context, ticket) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandGreen),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Excel", fontSize = 11.sp)
                            }
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(20.dp))

                        TextLabel("Empresa:")
                        CustomStyledTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            placeholder = "No detectado",
                            leadingIcon = Icons.Default.Business
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Total (Highlight)
                        TextLabel("Total:")
                        CustomStyledTextField(
                            value = total,
                            onValueChange = { total = it },
                            placeholder = "0.00",
                            leadingIcon = Icons.Default.Euro
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Fecha
                        TextLabel("Fecha:")
                        CustomStyledTextField(
                            value = date,
                            onValueChange = { date = it },
                            placeholder = "YYYY-MM-DD",
                            leadingIcon = Icons.Default.DateRange
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // CIF
                        TextLabel("CIF:")
                        CustomStyledTextField(
                            value = cif,
                            onValueChange = { cif = it },
                            placeholder = "No detectado",
                            leadingIcon = Icons.Default.Description
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Factura
                        TextLabel("Nº Factura:")
                        CustomStyledTextField(
                            value = invoiceNumber,
                            onValueChange = { invoiceNumber = it },
                            placeholder = "No detectado",
                            leadingIcon = Icons.Default.Numbers
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Row para IGIC y Base (2 columnas en móvil)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                TextLabel("Impuesto:")
                                CustomStyledTextField(
                                    value = igic,
                                    onValueChange = { igic = it },
                                    placeholder = "0.00",
                                    leadingIcon = Icons.Default.Euro
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                TextLabel("Base Imp.:")
                                CustomStyledTextField(
                                    value = baseAmount,
                                    onValueChange = { baseAmount = it },
                                    placeholder = "0.00",
                                    leadingIcon = Icons.Default.Euro
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))

                        // --- IMAGEN ANALIZADA ---
                        TextLabel("Imagen Analizada")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BrandCyan, RoundedCornerShape(8.dp))
                                .clickable { isImageZoomed = true } // Al pulsar, abre el modal
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = ticket?.image),
                                contentDescription = "Ticket Analizado",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    if (isImageZoomed) {
        Dialog(
            onDismissRequest = { isImageZoomed = false },
            properties = DialogProperties(usePlatformDefaultWidth = false) // Para que ocupe todo el ancho
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { isImageZoomed = false }, // Cerrar al tocar fuera
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.9f)
                        .clickable(enabled = false) {} // Evitar cerrar al tocar la imagen
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = ticket?.image),
                        contentDescription = "Zoomed Ticket",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Botón rojo de cerrar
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
fun TextLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.7f),
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}