package com.example.app_tickets.Navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.app_tickets.Model.HttpRepository
import com.example.app_tickets.View.EmailConfirmado
import com.example.app_tickets.View.EmailErrorScreen
import com.example.app_tickets.View.HistoryScreen
import com.example.app_tickets.View.LoginScreen
import com.example.app_tickets.View.ProfileScreen
import com.example.app_tickets.View.RegisterScreen
import com.example.app_tickets.View.TicketInfoScreen
import com.example.app_tickets.View.UploadTicketScreen
import com.example.app_tickets.ViewModel.HistoryViewModel
import com.example.app_tickets.ViewModel.LoginViewModel
import com.example.app_tickets.ViewModel.ProfileViewModel
import com.example.app_tickets.ViewModel.RegisterViewModel
import com.example.app_tickets.ViewModel.TicketInfoViewModel
import com.example.app_tickets.ViewModel.UploadTicketViewModel
import com.example.app_tickets.ViewModel.ViewModelFactory

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object History: Screen("history")
    object TicketDetail: Screen("ticket_detail")
    object Profile: Screen("profile")
    object UploadTicket: Screen("uploadTicket")
    object EmailConfirmado : Screen("email_confirmado")
    object EmailError : Screen("email_error")
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(
    navController: NavHostController,
    repository: HttpRepository
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(factory = ViewModelFactory(repository))
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.UploadTicket.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            val registerViewModel: RegisterViewModel = viewModel(factory = ViewModelFactory(repository))
            RegisterScreen(
                viewModel = registerViewModel,
                onRegisterSuccess = { },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.UploadTicket.route) {
            val uploadTicketViewModel: UploadTicketViewModel = viewModel(factory = ViewModelFactory(repository))
            UploadTicketScreen(
                viewModel = uploadTicketViewModel
            )
        }

        composable(Screen.History.route) {
            val historyViewModel: HistoryViewModel = viewModel(factory = ViewModelFactory(repository))

            HistoryScreen(
                viewModel = historyViewModel,
                onNavigateToUpload = {
                    navController.navigate(Screen.UploadTicket.route) {
                        popUpTo(Screen.History.route) { inclusive = true }
                    }
                },
                onNavigateToDetail = { uuid ->
                    navController.navigate("${Screen.TicketDetail.route}/$uuid")
                }
            )
        }

        composable("${Screen.TicketDetail.route}/{uuid}") { backStackEntry ->
            val ticketUuid = backStackEntry.arguments?.getString("uuid") ?: ""

            val infoViewModel: TicketInfoViewModel = viewModel(factory = ViewModelFactory(repository))
            infoViewModel.getTicketInfo(ticketUuid)

            TicketInfoScreen(viewModel = infoViewModel, onBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = ViewModelFactory(repository))
            ProfileScreen(
                viewModel = profileViewModel,
                onLogout = { navController.navigate("login") }
            )
        }

        composable(Screen.EmailConfirmado.route) {
            EmailConfirmado()
        }
        composable(Screen.EmailError.route) {
            EmailErrorScreen()
        }
    }
}