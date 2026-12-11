package ua.kpi.biogasmonitorapp_pw2.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BiogasScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object MainMenu : BiogasScreen(
        route = "main_menu",
        title = "Головне меню",
        icon = Icons.Default.Home
    )

    data object InputParams : BiogasScreen(
        route = "input_params",
        title = "Параметри",
        icon = Icons.Default.AddCircle
    )

    data object ProcessDetails : BiogasScreen(
        route = "process_details/{reactorId}",
        title = "Деталі",
        icon = Icons.Default.Info
    ) {
        fun createRoute(reactorId: String): String = "process_details/$reactorId"
    }

    data object History : BiogasScreen(
        route = "history",
        title = "Журнал БД",
        icon = Icons.Default.List
    )
}

val bottomNavItems = listOf(
    BiogasScreen.MainMenu,
    BiogasScreen.InputParams,
    BiogasScreen.History
)