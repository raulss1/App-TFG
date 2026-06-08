package com.example.app_tickets.UI

import android.content.Context
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.app_tickets.Client.RetrofitClient
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.Navigation.AppNavigation
import com.example.app_tickets.Navigation.Screen
import com.example.app_tickets.ViewModel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val deepLinkStatus by viewModel.deepLinkStatus.collectAsState()

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val repository = remember { HttpRepository(RetrofitClient.apiService, prefs) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBars = currentRoute != Screen.Login.route && currentRoute != Screen.Register.route

    LaunchedEffect(deepLinkStatus) {
        when (deepLinkStatus) {
            "success" -> {
                navController.navigate(Screen.EmailConfirmado.route)
                viewModel.clearDeepLink()
            }
            "error" -> {
                navController.navigate(Screen.EmailError.route)
                viewModel.clearDeepLink()
            }
        }
    }

    Scaffold(
        topBar = {
            if (showBars) {
                MyTopHeader(title = "App Tickets")
            }
        },
        bottomBar = {
            if (showBars) {
                MyBottomNavBar(navController)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AppNavigation(navController = navController, repository = repository)
        }
    }
}