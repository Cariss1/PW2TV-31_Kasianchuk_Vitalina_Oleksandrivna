package ua.kpi.biogasmonitorapp_pw2.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.kpi.biogasmonitorapp_pw2.screens.BiogasInputScreen
import ua.kpi.biogasmonitorapp_pw2.screens.HistoryPlaceholderScreen
import ua.kpi.biogasmonitorapp_pw2.screens.MainMenuScreen
import ua.kpi.biogasmonitorapp_pw2.screens.ProcessDetailsScreen
import ua.kpi.biogasmonitorapp_pw2.viewmodel.BiogasViewModel
import ua.kpi.biogasmonitorapp_pw2.screens.HistoryScreen

@Composable
fun BiogasAppNavigation(
    biogasViewModel: BiogasViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val uiState by biogasViewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(BiogasScreen.MainMenu.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BiogasScreen.MainMenu.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BiogasScreen.MainMenu.route) {
                MainMenuScreen(
                    uiState = uiState,
                    onSelectLevel = { biogasViewModel.setComplexityLevel(it) },
                    onSelectFilter = { biogasViewModel.setFilter(it) },
                    onDeleteReactor = { biogasViewModel.removeReactor(it) },
                    onNavigateToInput = {
                        navController.navigate(BiogasScreen.InputParams.route)
                    },
                    onNavigateToDetails = { reactorId ->
                        navController.navigate(BiogasScreen.ProcessDetails.createRoute(reactorId))
                    },
                    onNavigateToHistory = {
                        navController.navigate(BiogasScreen.History.route)
                    }
                )
            }

            composable(BiogasScreen.InputParams.route) {
                BiogasInputScreen(
                    onBack = { navController.navigateUp() },
                    onReactorValidated = { newReactor ->
                        biogasViewModel.addReactor(newReactor)
                    }
                )
            }

            composable(
                route = BiogasScreen.ProcessDetails.route,
                arguments = listOf(navArgument("reactorId") { type = NavType.StringType })
            ) { backStackEntry ->
                val reactorId = backStackEntry.arguments?.getString("reactorId") ?: ""
                val reactor = biogasViewModel.getReactorById(reactorId)
                ProcessDetailsScreen(
                    reactor = reactor,
                    onBack = { navController.navigateUp() }
                )
            }

            composable(BiogasScreen.History.route) {
                HistoryScreen(
                    records = uiState.filteredDbRecords,
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = { biogasViewModel.setSearchQuery(it) },
                    onResetDatabase = { biogasViewModel.resetDatabase() },
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}