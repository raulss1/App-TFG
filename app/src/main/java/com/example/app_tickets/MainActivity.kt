package com.example.app_tickets

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.example.app_tickets.Client.RetrofitClient
import com.example.app_tickets.Navigation.AppNavigation
import com.example.app_tickets.UI.MainScreen
import com.example.app_tickets.ViewModel.MainViewModel
import com.example.app_tickets.ui.theme.AppTicketsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            RetrofitClient.initializeCsrf()
        }

        viewModel.onDeepLink(extractDeepLinkStatus(intent))

        setContent {
            AppTicketsTheme {
                MainScreen(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.onDeepLink(extractDeepLinkStatus(intent))
    }

    private fun extractDeepLinkStatus(intent: Intent): String? {
        val data = intent.data
        return if (data?.scheme == "miapp" && data.host == "confirmar-correo") {
            data.pathSegments.firstOrNull()
        } else null
    }
}