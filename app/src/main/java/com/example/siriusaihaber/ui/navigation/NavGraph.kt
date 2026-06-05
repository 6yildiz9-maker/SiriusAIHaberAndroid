package com.example.siriusaihaber.ui.navigation

import androidx.compose.runtime.Composable
import android.net.Uri
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.siriusaihaber.ui.screens.*
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel

@Composable
fun SiriusNavGraph(
    navController: NavHostController,
    viewModel: HaberViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNewsClick = { newsId -> 
                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(
            route = Screen.NewsDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("newsId") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) { backStackEntry ->
            val newsId = backStackEntry.arguments?.getString("newsId") ?: ""
            val context = androidx.compose.ui.platform.LocalContext.current
            
            NewsDetailScreen(
                newsId = newsId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onShareClick = {
                    viewModel.selectedArticle.value?.let { article ->
                        val sendIntent: android.content.Intent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "${article.title}\n\nDetaylar için: ${article.displayLink}")
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                        viewModel.recordShare()
                    }
                }
            )
        }
        
        composable(Screen.Categories.route) {
            CategoriesScreen(
                viewModel = viewModel,
                onCategoryClick = { categoryName ->
                    navController.navigate(Screen.CategoryDetail.createRoute(categoryName))
                }
            )
        }
        
        composable(
            route = Screen.CategoryDetail.route,
            arguments = listOf(
                androidx.navigation.navArgument("categoryName") { type = androidx.navigation.NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName")?.let(Uri::decode) ?: "Tümü"
            CategoryNewsScreen(
                categoryName = categoryName,
                viewModel = viewModel,
                onNewsClick = { newsId: String ->
                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Search.route) {
            SearchScreen(
                viewModel = viewModel,
                onNewsClick = { newsId: String ->
                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Bookmarks.route) {
            BookmarksScreen(
                viewModel = viewModel,
                onNewsClick = { newsId: String ->
                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                },
                onExploreClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                onBookmarksClick = {
                    navController.navigate(Screen.Bookmarks.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
