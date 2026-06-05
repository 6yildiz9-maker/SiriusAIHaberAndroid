package com.example.siriusaihaber.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siriusaihaber.data.models.NewsCategoryNormalizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    viewModel: com.example.siriusaihaber.ui.viewmodel.HaberViewModel,
    onCategoryClick: (String) -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val categoryCounts by viewModel.categoryCounts.collectAsState()
    val visibleCategories = remember(categories) {
        NewsCategoryNormalizer.cleanList(categories, includeAll = false)
    }
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Kategoriler",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                )
            )
        }
    ) { padding ->
        if (visibleCategories.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(strokeWidth = 3.dp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(visibleCategories, key = { it }) { categoryName ->
                    CategoryCard(
                        categoryName = categoryName,
                        count = categoryCounts[categoryName] ?: 0,
                        onClick = { onCategoryClick(categoryName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    categoryName: String,
    count: Int,
    onClick: () -> Unit
) {
    val categoryColor = categoryColor(categoryName)
    val icon = categoryIcon(categoryName)

    val gradientColors = listOf(
        categoryColor,
        categoryColor.copy(alpha = 0.8f)
    )
    
    Card(
        modifier = Modifier
            .aspectRatio(1.1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(20.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(24.dp)
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (count > 0) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "$count Haber",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun categoryColor(categoryName: String): Color = when (categoryName) {
    "Gündem", "Siyaset" -> Color(0xFFC92A3B)
    "Spor" -> Color(0xFF16805F)
    "Ekonomi" -> Color(0xFFC27803)
    "Dünya" -> Color(0xFF3157D5)
    "Teknoloji" -> Color(0xFF0F766E)
    "Sağlık" -> Color(0xFF6D55C8)
    "Kültür", "Sanat" -> Color(0xFFB13C7A)
    "Eğitim" -> Color(0xFF8A5B12)
    "Magazin" -> Color(0xFFB73561)
    "Yaşam" -> Color(0xFF1A9A7A)
    "Otomobil" -> Color(0xFF475569)
    else -> listOf(
        Color(0xFF0F766E),
        Color(0xFF7A4E12),
        Color(0xFF3E4CB8),
        Color(0xFFA43A52)
    )[kotlin.math.abs(categoryName.hashCode()) % 4]
}

private fun categoryIcon(categoryName: String) = when (categoryName) {
    "Gündem" -> Icons.Default.Newspaper
    "Siyaset" -> Icons.Default.AccountBalance
    "Spor" -> Icons.Default.SportsSoccer
    "Ekonomi" -> Icons.AutoMirrored.Filled.TrendingUp
    "Dünya" -> Icons.Default.Public
    "Teknoloji" -> Icons.Default.Memory
    "Sağlık" -> Icons.Default.HealthAndSafety
    "Kültür", "Sanat" -> Icons.Default.Palette
    "Eğitim" -> Icons.Default.School
    "Yaşam" -> Icons.Default.LocalFlorist
    "Otomobil" -> Icons.Default.DirectionsCar
    else -> Icons.Default.Topic
}
