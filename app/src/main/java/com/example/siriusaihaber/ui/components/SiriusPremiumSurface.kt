package com.example.siriusaihaber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val SiriusPremiumBase = Color(0xFF101827)
val SiriusPremiumHigh = Color(0xFF17233A)
val SiriusPremiumText = Color.White
val SiriusPremiumMuted = Color(0xFFD6DCE8)

@Composable
fun isSiriusDarkMode(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun siriusPremiumBase(): Color = if (isSiriusDarkMode()) {
    SiriusPremiumBase
} else {
    Color.White
}

@Composable
fun siriusPremiumHigh(): Color = if (isSiriusDarkMode()) {
    SiriusPremiumHigh
} else {
    Color(0xFFE9EDF5)
}

@Composable
fun siriusPremiumText(): Color = if (isSiriusDarkMode()) {
    Color.White
} else {
    Color(0xFF101827)
}

@Composable
fun siriusPremiumMuted(): Color = if (isSiriusDarkMode()) {
    SiriusPremiumMuted
} else {
    Color(0xFF5C6678)
}

@Composable
fun siriusPremiumWeakOverlay(): Color = if (isSiriusDarkMode()) {
    Color.White.copy(alpha = 0.10f)
} else {
    Color.Black.copy(alpha = 0.05f)
}

@Composable
fun siriusPremiumBrush(): Brush = if (isSiriusDarkMode()) {
    Brush.linearGradient(
        listOf(
            Color(0xFF101827),
            Color(0xFF12203A),
            Color(0xFF0B1222)
        )
    )
} else {
    Brush.linearGradient(
        listOf(
            Color.White,
            Color(0xFFF3F6FB),
            Color(0xFFE8EDF6)
        )
    )
}

@Composable
fun SiriusPremiumCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(siriusPremiumBrush()),
            content = content
        )
    }
}
