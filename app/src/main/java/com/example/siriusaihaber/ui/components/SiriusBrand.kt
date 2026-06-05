package com.example.siriusaihaber.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SiriusLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    shadowElevation: Dp = 0.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SiriusLogo")
    
    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteTransitionSpec(),
        label = "OrbitRotation"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val canvasSize = this.size.width
            val scale = canvasSize / 100f

            // 1. Ana Mavi Küre (Gradyan)
            val mainSphereBrush = Brush.radialGradient(
                colors = listOf(Color(0xFF35A9FF), Color(0xFF0873D7)),
                center = Offset(50f * scale, 53f * scale),
                radius = 32f * scale
            )
            drawCircle(
                brush = mainSphereBrush,
                radius = 32f * scale,
                center = Offset(50f * scale, 50f * scale)
            )

            // 2. İç Parlama
            drawCircle(
                color = Color(0xFF9AD0FF).copy(alpha = 0.45f),
                radius = 20f * scale,
                center = Offset(50f * scale, 50f * scale)
            )

            // 3. Yörünge Yayı (Statik)
            val orbitPath = PathParser().parsePathString("M18,70 C30,90 62,95 78,78").toPath()
            withTransform({
                scale(scale, scale, Offset.Zero)
            }) {
                drawPath(
                    path = orbitPath,
                    color = Color(0xFFFFA51F).copy(alpha = 0.95f),
                    style = Stroke(width = 5.2f, cap = StrokeCap.Round)
                )
            }

            // 4. Sirius Yıldızı (Beyaz Nokta)
            drawCircle(
                color = Color.White,
                radius = 2.5f * scale,
                center = Offset(70.5f * scale, 31.4f * scale)
            )

            // 5. Turuncu Küre (Hareketli)
            withTransform({
                rotate(orbitRotation, Offset(50f * scale, 50f * scale))
            }) {
                drawCircle(
                    color = Color(0xFFFFA51F),
                    radius = 5.6f * scale,
                    center = Offset(79.5f * scale, 20.9f * scale)
                )
            }

            // 6. Modern "S" Harfi
            val sPathString = "M31.2,69.5 C34.5,78.2 42.8,82.8 53.5,82.8 C63.5,82.8 69.8,77.5 69.8,69.5 C69.8,62.2 65.2,58.2 53.5,55.8 L47.6,54.5 C39.5,52.8 35.8,49.2 35.8,43.5 C35.8,36.5 42.5,30.8 52.8,30.8 C60.5,30.8 67.5,34.5 69.8,41.5 L81.2,34.5 C75.5,24.5 65.5,19.5 52.5,19.5 C38.5,19.5 26.5,29.5 26.5,43.5 C26.5,54.5 32.5,61.5 45.5,64.2 L51.5,65.5 C59.5,67.2 63.2,70.8 63.2,76.5 C63.2,82.8 57.5,87.5 48.5,87.5 C38.5,87.5 31.5,81.5 27.5,73.5 Z"
            val sPath = PathParser().parsePathString(sPathString).toPath()
            withTransform({
                scale(scale, scale, Offset.Zero)
            }) {
                drawPath(
                    path = sPath,
                    color = Color.White
                )
            }
        }
    }
}

private fun infiniteTransitionSpec() = infiniteRepeatable<Float>(
    animation = tween(durationMillis = 3000, easing = LinearEasing),
    repeatMode = RepeatMode.Restart
)
