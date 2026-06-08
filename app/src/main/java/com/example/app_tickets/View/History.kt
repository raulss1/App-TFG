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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.app_tickets.Model.Ticket
import com.example.app_tickets.ViewModel.HistoryViewModel
import com.example.app_tickets.ViewModel.TicketSortOrder
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateToUpload: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val tickets by viewModel.filteredTickets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val dateRange by viewModel.dateRange.collectAsState()
    val priceRange by viewModel.priceRange.collectAsState()
    val maxPrice by viewModel.maxPrice.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.historyTickets()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(BgPurple, BgDark)))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historial de Tickets",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier
                        .drawBehind {
                            drawLine(
                                color = BrandCyan,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = 8f
                            )
                        }
                        .padding(start = 8.dp)
                )

                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            exportToExcel(context, tickets)
                        } else {
                            Toast.makeText(context, "Android version not supported for export", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandGreen),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Exportar a Excel")
                }
            }

            HistoryToolbar(
                searchQuery = searchQuery,
                onSearchChange = viewModel::updateSearchQuery,
                dateRange = dateRange,
                onDateRangeChange = viewModel::updateDateRange,
                priceRange = priceRange,
                onPriceRangeChange = viewModel::updatePriceRange,
                maxPrice = maxPrice,
                sortOrder = sortOrder,
                onSortChange = viewModel::updateSortOrder
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            when {
                isLoading -> {
                    LoadingStatus()
                }
                tickets.isEmpty() -> {
                    EmptyState(onNavigateToUpload)
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(tickets) { ticket ->
                            TicketCard(ticket = ticket, onNavigateToDetail = onNavigateToDetail)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryToolbar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    dateRange: Pair<Long?, Long?>,
    onDateRangeChange: (Long?, Long?) -> Unit,
    priceRange: ClosedFloatingPointRange<Float>,
    onPriceRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    maxPrice: Float,
    sortOrder: TicketSortOrder,
    onSortChange: (TicketSortOrder) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Buscar por compañía o CIF...", color = Color.White.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandCyan) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandCyan,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = BrandCyan
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dateText = if (dateRange.first != null && dateRange.second != null) {
                "${dateFormatter.format(Date(dateRange.first!!))} - ${dateFormatter.format(Date(dateRange.second!!))}"
            } else {
                "Filtrar por fecha"
            }

            OutlinedCard(
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = InputBg, contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp), tint = BrandCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(dateText, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // 3. Sorting
            var sortExpanded by remember { mutableStateOf(false) }
            val sortLabel = when (sortOrder) {
                TicketSortOrder.DATE_DESC -> "Más reciente"
                TicketSortOrder.DATE_ASC -> "Menos reciente"
                TicketSortOrder.PRICE_DESC -> "Mayor precio"
                TicketSortOrder.PRICE_ASC -> "Menor precio"
            }

            ExposedDropdownMenuBox(
                expanded = sortExpanded,
                onExpandedChange = { sortExpanded = !sortExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = sortLabel,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded) },
                    modifier = Modifier.menuAnchor(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    )
                )
                ExposedDropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                    modifier = Modifier.background(BgDark)
                ) {
                    DropdownMenuItem(
                        text = { Text("Date: Most recent", color = Color.White) },
                        onClick = { onSortChange(TicketSortOrder.DATE_DESC); sortExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Date: Oldest first", color = Color.White) },
                        onClick = { onSortChange(TicketSortOrder.DATE_ASC); sortExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Amount: Highest to lowest", color = Color.White) },
                        onClick = { onSortChange(TicketSortOrder.PRICE_DESC); sortExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Amount: Lowest to highest", color = Color.White) },
                        onClick = { onSortChange(TicketSortOrder.PRICE_ASC); sortExpanded = false }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Rango de precios", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(
                    "${String.format("%.2f", priceRange.start)}€ - ${String.format("%.2f", priceRange.endInclusive)}€",
                    color = BrandCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            RangeSlider(
                value = priceRange,
                onValueChange = onPriceRangeChange,
                valueRange = 0f..maxOf(maxPrice, 100f),
                colors = SliderDefaults.colors(
                    thumbColor = BrandCyan,
                    activeTrackColor = BrandCyan,
                    inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                )
            )
        }
    }

    if (showDatePicker) {
        val dateRangePickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onDateRangeChange(dateRangePickerState.selectedStartDateMillis, dateRangePickerState.selectedEndDateMillis)
                    showDatePicker = false
                }) {
                    Text("OK", color = BrandCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDateRangeChange(null, null)
                    showDatePicker = false
                }) {
                    Text("Clear", color = Color.White.copy(alpha = 0.6f))
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                title = { Text("Select date range", modifier = Modifier.padding(16.dp)) },
                showModeToggle = false,
                modifier = Modifier.weight(1f),
                colors = DatePickerDefaults.colors(
                    containerColor = BgDark,
                    titleContentColor = Color.White,
                    headlineContentColor = Color.White,
                    weekdayContentColor = Color.White.copy(alpha = 0.6f),
                    subheadContentColor = Color.White.copy(alpha = 0.6f),
                    yearContentColor = Color.White,
                    selectedYearContainerColor = BrandCyan,
                    selectedYearContentColor = BgDark,
                    dayContentColor = Color.White,
                    selectedDayContainerColor = BrandCyan,
                    selectedDayContentColor = BgDark,
                    todayContentColor = BrandCyan,
                    todayDateBorderColor = BrandCyan
                )
            )
        }
    }
}

@Composable
fun LoadingStatus() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = BrandCyan)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Loading your history...", color = Color.White.copy(alpha = 0.6f))
    }
}

@Composable
fun EmptyState(onNavigateToUpload: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ListAlt,
            contentDescription = "Empty",
            tint = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "You don't have any saved tickets yet.", color = Color.White.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onNavigateToUpload,
            colors = ButtonDefaults.buttonColors(containerColor = BrandCyan, contentColor = BgDark),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text("Upload my first ticket", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TicketCard(ticket: Ticket, onNavigateToDetail: (String) -> Unit) {
    val imageUrl = when {
        ticket.image.isNullOrEmpty() -> "https://via.placeholder.com/300"
        ticket.image.startsWith("/") -> "http://10.0.2.2:8000${ticket.image}"
        else -> ticket.image
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToDetail(ticket.uuid ?: "") },
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color.Black)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(model = imageUrl),
                    contentDescription = "Ticket Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.8f
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(Color.Black.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, BrandCyan, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = ticket.date ?: "No date",
                        color = BrandCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = ticket.companyName ?: "No Name",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Total", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                    Text(
                        text = "${ticket.total ?: "0.00"} €",
                        color = BrandCyan,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { onNavigateToDetail(ticket.uuid ?: "") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Ver Detalles")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "View", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

fun exportToExcel(context: Context, ticket: Ticket) {
    exportToExcel(context, listOf(ticket))
}

@RequiresApi(Build.VERSION_CODES.O)
fun exportToExcel(context: Context, tickets: List<Ticket>) {
    Toast.makeText(context, "Generating Excel, please wait...", Toast.LENGTH_SHORT).show()

    try {
        val workbook: Workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Data")

        val headers = listOf("uuid", "image", "company_name", "total", "date", "igic", "base_amount", "cif", "invoice_number")
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, title ->
            headerRow.createCell(index).setCellValue(title)
        }

        var rowNum = 1
        for (ticket in tickets) {
            val row = sheet.createRow(rowNum++)
            row.createCell(0).setCellValue(ticket.uuid.toString())
            row.createCell(1).setCellValue(ticket.image.toString())
            row.createCell(2).setCellValue(ticket.companyName.toString())
            row.createCell(3).setCellValue(ticket.total.toString())
            row.createCell(4).setCellValue(ticket.date.toString())
            row.createCell(5).setCellValue(ticket.igic.toString())
            row.createCell(6).setCellValue(ticket.baseAmount.toString())
            row.createCell(7).setCellValue(ticket.cif.toString())
            row.createCell(8).setCellValue(ticket.invoiceNumber.toString())
        }

        val currentDateTime = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm-ss")
        val formattedDate = currentDateTime.format(formatter)
        val fileName = "Filtered_History_$formattedDate.xlsx"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { fileOut ->
                    workbook.write(fileOut)
                }
            }
        } else {
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!directory.exists()) directory.mkdirs()
            val file = File(directory, fileName)
            FileOutputStream(file).use { fileOut ->
                workbook.write(fileOut)
            }
        }

        Toast.makeText(context, "Excel saved to Downloads", Toast.LENGTH_LONG).show()
        workbook.close()

    } catch (e: Exception) {
        Toast.makeText(context, "Error creating Excel", Toast.LENGTH_LONG).show()
    }
}