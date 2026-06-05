package com.example.siriusaihaber.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.siriusaihaber.ui.components.SiriusLogoMark
import kotlinx.coroutines.launch

@Composable
fun SiriusLaunchScreen() {
    val markScale = remember { Animatable(0.6f) }
    val orbitProgress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "sirius-pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg-pulse"
    )

    LaunchedEffect(Unit) {
        // Logo ölçeklenerek gelir
        launch {
            markScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
        
        // İstediğiniz yörünge animasyonu: Turuncu küre döner ve iz bırakır
        launch {
            orbitProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1400, delayMillis = 200, easing = FastOutSlowInEasing)
            )
        }

        // Metinlerin yavaşça belirmesi
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600, delayMillis = 1000)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16)),
        contentAlignment = Alignment.Center
    ) {
        // Arka plan derinlik efekti
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1E3A8A).copy(alpha = 0.15f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.8f * pulse
                ),
                radius = size.minDimension * 0.8f,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            SiriusLogoMark(
                modifier = Modifier
                    .scale(markScale.value)
                    .size(120.dp),
                size = 120.dp,
                shadowElevation = 20.dp
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(contentAlpha.value)
            ) {
                Text(
                    text = "Sirius AI Haber",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Yapay Zeka Destekli Akıllı Akış",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA8B3C4),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
