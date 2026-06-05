package com.example.siriusaihaber

import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.siriusaihaber.ui.components.AdMobBanner
import com.example.siriusaihaber.ui.components.AdUnits
import com.example.siriusaihaber.ui.components.RadioEdgeBar
import com.example.siriusaihaber.ui.components.SiriusBottomNavigation
import com.example.siriusaihaber.ui.navigation.Screen
import com.example.siriusaihaber.ui.navigation.SiriusNavGraph
import com.example.siriusaihaber.ui.screens.SiriusLaunchScreen
import com.example.siriusaihaber.ui.theme.SiriusAIHaberTheme
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_NEWS_ID = "com.example.siriusaihaber.extra.NEWS_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideStatusBar()
        val initialNewsId = intent?.getStringExtra(EXTRA_NEWS_ID)
        
        setContent {
            val viewModel: HaberViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            var showLaunchScreen by remember { mutableStateOf(true) }
            
            splashScreen.setKeepOnScreenCondition {
                false
            }

            LaunchedEffect(Unit) {
                delay(1850)
                showLaunchScreen = false
            }

            SiriusAIHaberTheme(darkTheme = isDarkMode) {
                Crossfade(
                    targetState = showLaunchScreen,
                    animationSpec = tween(durationMillis = 420),
                    label = "launch-crossfade"
                ) { isLaunchVisible ->
                    if (isLaunchVisible) {
                        SiriusLaunchScreen()
                    } else {
                        SiriusHaberApp(
                            viewModel = viewModel,
                            initialNewsId = initialNewsId
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideStatusBar()
    }

    private fun hideStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

@Composable
fun SiriusHaberApp(
    viewModel: HaberViewModel,
    initialNewsId: String? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var consumedInitialNewsId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialNewsId) {
        val targetNewsId = initialNewsId?.takeIf { it.isNotBlank() }
        if (targetNewsId != null && consumedInitialNewsId != targetNewsId) {
            consumedInitialNewsId = targetNewsId
            navController.navigate(Screen.NewsDetail.createRoute(targetNewsId)) {
                launchSingleTop = true
            }
        }
    }
    
    // Bottom nav gösterilecek ekranlar
    val bottomNavScreens = listOf(
        Screen.Home.route,
        Screen.Categories.route,
        Screen.Search.route,
        Screen.Bookmarks.route,
        Screen.Profile.route
    )
    
    val showBottomNav = currentRoute in bottomNavScreens
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomNav) {
                val currentScreen = when (currentRoute) {
                    Screen.Home.route -> Screen.Home
                    Screen.Categories.route -> Screen.Categories
                    Screen.Search.route -> Screen.Search
                    Screen.Bookmarks.route -> Screen.Bookmarks
                    Screen.Profile.route -> Screen.Profile
                    else -> Screen.Home
                }
                
                Column {
                    AdMobBanner(adUnitId = AdUnits.BOTTOM_BANNER)
                    SiriusBottomNavigation(
                        currentScreen = currentScreen,
                        onScreenSelected = { screen ->
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            SiriusNavGraph(
                navController = navController,
                viewModel = viewModel,
                modifier = Modifier.padding(padding)
            )
            RadioEdgeBar(
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.CenterEnd)
                    .padding(bottom = padding.calculateBottomPadding())
            )
        }
    }
}
