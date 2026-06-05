package com.example.siriusaihaber.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.siriusaihaber.ui.screens.HaberScreen
import com.example.siriusaihaber.ui.screens.KategoriScreen
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Haberler", Icons.Default.Home)
    object Categories : Screen("categories", "Kategoriler", Icons.Default.Category)
    object Settings : Screen("settings", "Ayarlar", Icons.Default.Settings)
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: HaberViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HaberScreen(viewModel = viewModel)
        }
        composable(Screen.Categories.route) {
            KategoriScreen()
        }
        composable(Screen.Settings.route) {
            // Ayarlar ekranı şimdilik boş
        }
    }
}
