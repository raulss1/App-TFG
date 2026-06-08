package com.example.app_tickets.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Model.Ticket
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class TicketSortOrder {
    DATE_DESC, DATE_ASC, PRICE_DESC, PRICE_ASC
}

class HistoryViewModel(private val repository: HttpRepository): ViewModel() {

    private val _historyTickets = MutableStateFlow<List<Ticket>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _dateRange = MutableStateFlow<Pair<Long?, Long?>>(null to null)
    val dateRange = _dateRange.asStateFlow()

    private val _priceRange = MutableStateFlow(0f..1000f)
    val priceRange = _priceRange.asStateFlow()

    private val _sortOrder = MutableStateFlow(TicketSortOrder.DATE_DESC)
    val sortOrder = _sortOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val filteredTickets: StateFlow<List<Ticket>> = combine(
        _historyTickets,
        _searchQuery,
        _dateRange,
        _priceRange,
        _sortOrder
    ) { tickets, query, dateRange, priceRange, sort ->
        var result = tickets

        Log.d("HistoryVM", "Filtrando ${tickets.size} tickets")

        // 1. Buscador por Nombre de Empresa o CIF
        if (query.isNotBlank()) {
            result = result.filter {
                it.companyName?.contains(query, ignoreCase = true) == true ||
                        it.cif?.contains(query, ignoreCase = true) == true
            }
        }

        // 2. Filtro por Rango de Fechas
        val (start, end) = dateRange
        if (start != null || end != null) {
            result = result.filter { ticket ->
                val ticketDate = try {
                    ticket.date?.let {
                        // Intentamos parsear varios formatos comunes
                        parseDate(it)
                    }
                } catch (e: Exception) {
                    null
                }

                if (ticketDate == null) {
                    Log.w("HistoryVM", "No se pudo parsear la fecha: ${ticket.date}")
                    true // Si no hay fecha o falla el parseo, lo mostramos por defecto
                }
                else {
                    val afterStart = start?.let { ticketDate >= it } ?: true
                    val beforeEnd = end?.let { ticketDate <= it } ?: true
                    afterStart && beforeEnd
                }
            }
        }

        // 3. Filtro por Rango de Precios
        result = result.filter { ticket ->
            val total = ticket.total?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
            total >= priceRange.start && total <= priceRange.endInclusive
        }

        // 4. Ordenamiento
        result = when (sort) {
            TicketSortOrder.DATE_DESC -> result.sortedByDescending { it.date }
            TicketSortOrder.DATE_ASC -> result.sortedBy { it.date }
            TicketSortOrder.PRICE_DESC -> result.sortedByDescending { it.total?.replace(",", ".")?.toDoubleOrNull() ?: 0.0 }
            TicketSortOrder.PRICE_ASC -> result.sortedBy { it.total?.replace(",", ".")?.toDoubleOrNull() ?: 0.0 }
        }

        Log.d("HistoryVM", "Resultado tras filtros: ${result.size} tickets")
        result
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private fun parseDate(dateStr: String): Long? {
        val formats = listOf("yyyy-MM-dd", "dd/MM/yyyy", "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss")
        for (format in formats) {
            try {
                return SimpleDateFormat(format, Locale.getDefault()).parse(dateStr)?.time
            } catch (e: Exception) {}
        }
        return null
    }

    val maxPrice: StateFlow<Float> = _historyTickets.map { tickets ->
        tickets.maxOfOrNull { it.total?.replace(",", ".")?.toFloatOrNull() ?: 0f } ?: 1000f
    }.stateIn(viewModelScope, SharingStarted.Lazily, 1000f)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateDateRange(start: Long?, end: Long?) {
        _dateRange.value = start to end
    }

    fun updatePriceRange(range: ClosedFloatingPointRange<Float>) {
        _priceRange.value = range
    }

    fun updateSortOrder(order: TicketSortOrder) {
        _sortOrder.value = order
    }

    fun historyTickets(){
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("HistoryVM", "Llamando a getAllUserTickets...")
                val response = repository.getAllUserTickets()
                if(response.isSuccessful){
                    val tickets = response.body() ?: emptyList()
                    Log.d("HistoryVM", "Tickets recibidos: ${tickets.size}")
                    _historyTickets.value = tickets

                    val max = tickets.maxOfOrNull { it.total?.replace(",", ".")?.toFloatOrNull() ?: 0f } ?: 1000f
                    // Resetear el rango de precio para mostrar todos al cargar
                    _priceRange.value = 0f..max
                } else {
                    Log.e("HistoryVM", "Error en respuesta: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception){
                Log.e("HistoryVM", "Excepción al cargar tickets", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}