package com.example.siriusaihaber.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.siriusaihaber.data.models.Article
import com.example.siriusaihaber.ui.theme.SiriusBlue

@Composable
fun HeroNewsCard(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NewsImageSurface(
                article = article,
                contentDescription = article.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.8f)
                            ),
                            startY = 100f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CategoryChip(text = article.category ?: "Genel")
                    if (article.published.contains("dakika") && article.published != "Bilinmiyor") {
                        BreakingBadge()
                    }
                }

                Column {
                    Text(
                        text = article.title ?: "",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            lineHeight = 28.sp
                        ),
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = article.displaySource,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = article.timeAgo,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactNewsCard(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val premiumText = siriusPremiumText()
    val premiumMuted = siriusPremiumMuted()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = siriusPremiumBase()
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(siriusPremiumBrush())
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NewsImageSurface(
                article = article,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = article.title ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = premiumText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = article.displaySource,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.labelMedium,
                        color = premiumMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "•",
                        color = premiumMuted.copy(alpha = 0.58f)
                    )
                    Text(
                        text = article.published,
                        style = MaterialTheme.typography.labelMedium,
                        color = premiumMuted
                    )
                }
            }

            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = "Aç",
                    tint = premiumMuted
                )
            }
        }
    }
}

@Composable
fun NewsImageSurface(
    article: Article,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imageUrl = article.imageUrl?.trim()?.takeIf { it.isNotBlank() }
    var imageFailed by remember(imageUrl) { mutableStateOf(false) }

    if (imageUrl != null && !imageFailed) {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            onError = { imageFailed = true }
        )
    } else {
        NewsImageFallback(
            title = article.title.orEmpty(),
            category = article.category ?: "Genel",
            source = article.displaySource,
            modifier = modifier
        )
    }
}

@Composable
private fun NewsImageFallback(
    title: String,
    category: String,
    source: String,
    modifier: Modifier = Modifier
) {
    val baseColor = categoryFallbackColor(category)
    val hashShift = ((title.hashCode().ushr(1) % 32) - 16) / 100f
    val secondColor = baseColor.copy(
        red = (baseColor.red + hashShift).coerceIn(0f, 1f),
        green = (baseColor.green + (hashShift / 2)).coerceIn(0f, 1f),
        blue = (baseColor.blue - hashShift).coerceIn(0f, 1f)
    )
    val initial = title
        .trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: category.take(1).uppercase()

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    baseColor,
                    secondColor,
                    Color(0xFF111827)
                )
            )
        )
    ) {
        SiriusLogoMark(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp),
            size = 42.dp
        )
        Text(
            text = initial,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = 72.sp,
                lineHeight = 76.sp
            ),
            color = Color.White.copy(alpha = 0.24f),
            textAlign = TextAlign.Center
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.15f)
            ) {
                Text(
                    text = category,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = source,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryFallbackColor(category: String): Color {
    return when (category.lowercase()) {
        "gündem", "gundem" -> Color(0xFFC92A3B)
        "spor" -> Color(0xFF16805F)
        "ekonomi" -> Color(0xFFC27803)
        "dünya", "dunya" -> Color(0xFF3157D5)
        "kültür", "kultur" -> Color(0xFFB13C7A)
        "teknoloji" -> Color(0xFF0F766E)
        "sağlık", "saglik" -> Color(0xFF6D55C8)
        else -> SiriusBlue
    }
}

@Composable
fun BreakingBadge() {
    Row(
        modifier = Modifier
            .background(
                color = Color(0xFFDC2626).copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse
            ),
            label = ""
        )

        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color.White, RoundedCornerShape(4.dp))
                .scale(scale)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "SON DAKİKA",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

@Composable
fun CategoryChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val categoryColors = mapOf(
        "Gündem" to Color(0xFFC92A3B),
        "Spor" to Color(0xFF16805F),
        "Ekonomi" to Color(0xFFC27803),
        "Dünya" to Color(0xFF3157D5),
        "Kültür" to Color(0xFFB13C7A),
        "Teknoloji" to Color(0xFF0F766E),
        "Sağlık" to Color(0xFF6D55C8)
    )

    val color = categoryColors[text] ?: Color(0xFF475569)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            ),
            color = color
        )
    }
}
