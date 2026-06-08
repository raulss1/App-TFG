package com.example.app_tickets.ViewModel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel : ViewModel() {
    private val _deepLinkStatus = MutableStateFlow<String?>(null)
    val deepLinkStatus: StateFlow<String?> = _deepLinkStatus

    fun onDeepLink(status: String?) {
        if (status != null) _deepLinkStatus.value = status
    }

    fun clearDeepLink() {
        _deepLinkStatus.value = null
    }
}