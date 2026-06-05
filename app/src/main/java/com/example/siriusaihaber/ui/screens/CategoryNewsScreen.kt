package com.example.siriusaihaber.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.siriusaihaber.ui.components.CompactNewsCard
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryNewsScreen(
    categoryName: String,
    viewModel: HaberViewModel,
    onNewsClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    // Kategoriyi seç ve filtrelenmiş haberleri al
    LaunchedEffect(categoryName) {
        viewModel.loadCategoryArticles(categoryName)
    }

    val filteredArticles by viewModel.categoryArticles.collectAsState()
    val isLoading by viewModel.isCategoryLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(categoryName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (filteredArticles.isEmpty() && !isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Bu kategoride henüz haber bulunmuyor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredArticles) { article ->
                        CompactNewsCard(
                            article = article,
                            onClick = { onNewsClick(article.id?.toString() ?: "") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
