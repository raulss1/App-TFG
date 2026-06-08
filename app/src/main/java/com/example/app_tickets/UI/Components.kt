package com.example.app_tickets.UI

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopHeader(title: String) {
    TopAppBar(
        title = { Text(title) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
fun MyBottomNavBar(navController: NavController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "uploadTicket",
            onClick = {
                if (currentRoute != "uploadTicket") navController.navigate("uploadTicket")
            },
            icon = { Icon(Icons.Default.Upload, contentDescription = "uploadTicket") },
            label = { Text("Subir Ticket") }
        )

        NavigationBarItem(
            selected = currentRoute == "history",
            onClick = {
                if (currentRoute != "history") navController.navigate("history")
            },
            icon = { Icon(Icons.Default.History, contentDescription = "History") },
            label = { Text("Historial") }
        )

        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = {
                if (currentRoute != "profile") navController.navigate("profile")
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "profile") },
            label = { Text("Perfil") }
        )
    }
}