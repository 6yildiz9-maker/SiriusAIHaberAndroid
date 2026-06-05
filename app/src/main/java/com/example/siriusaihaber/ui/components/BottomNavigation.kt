package com.example.siriusaihaber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.siriusaihaber.ui.navigation.Screen

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun SiriusBottomNavigation(
    currentScreen: Screen?,
    onScreenSelected: (Screen) -> Unit
) {
    val items = listOf(
        BottomNavItem(Screen.Home, "Keşfet", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(Screen.Categories, "Kategoriler", Icons.Filled.Category, Icons.Outlined.Category),
        BottomNavItem(Screen.Search, "Arama", Icons.Filled.Search, Icons.Outlined.Search),
        BottomNavItem(Screen.Bookmarks, "Kaydedilen", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        BottomNavItem(Screen.Profile, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
    )
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.height(64.dp)
        ) {
            items.forEach { item ->
                val isSelected = when (item.screen) {
                    is Screen.Home -> currentScreen is Screen.Home
                    is Screen.Categories -> currentScreen is Screen.Categories
                    is Screen.Search -> currentScreen is Screen.Search
                    is Screen.Bookmarks -> currentScreen is Screen.Bookmarks
                    is Screen.Profile -> currentScreen is Screen.Profile
                    else -> currentScreen?.route == item.screen.route
                }
                
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    label = null, // Modern görünüm için etiketi kaldırdık veya sadece seçili olunca gösterebiliriz
                    selected = isSelected,
                    onClick = { onScreenSelected(item.screen) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                )
            }
        }
    }
}
