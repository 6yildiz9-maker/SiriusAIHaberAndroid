package com.example.siriusaihaber.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.siriusaihaber.data.remote.RadioService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RadioEdgeBar(
    modifier: Modifier = Modifier
) {
    val radioService = remember { RadioService() }
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val powerColor = when {
        isPlaying || isLoading -> Color(0xFF18C56E)
        else -> Color(0xFFFF4D5E)
    }
    val width by animateDpAsState(
        targetValue = if (expanded) 112.dp else 30.dp,
        label = "radio-edge-width"
    )

    fun stopRadio() {
        player?.runCatching {
            stop()
            release()
        }
        player = null
        isPlaying = false
        isLoading = false
    }

    fun startRadio() {
        if (isLoading || isPlaying) return
        isLoading = true
        scope.launch {
            try {
                val audioUrl = withContext(Dispatchers.IO) {
                    val status = radioService.getStatus()
                    status.current?.audioUrl ?: status.upcoming.firstOrNull()?.audioUrl
                }
                if (audioUrl.isNullOrBlank()) {
                    isLoading = false
                    isPlaying = false
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    player?.release()
                    player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                        )
                        setDataSource(audioUrl)
                        setOnPreparedListener {
                            it.start()
                            isLoading = false
                            isPlaying = true
                        }
                        setOnCompletionListener { stopRadio() }
                        setOnErrorListener { _, _, _ ->
                            stopRadio()
                            true
                        }
                        prepareAsync()
                    }
                }
            } catch (_: Exception) {
                stopRadio()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopRadio() }
    }

    Surface(
        modifier = modifier
            .width(width)
            .height(52.dp),
        shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
        tonalElevation = 8.dp,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(52.dp)
                    .clickable { expanded = !expanded },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "<",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Black
                )
            }
            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier.width(82.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Radyo",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            if (isPlaying || isLoading) stopRadio() else startRadio()
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = if (isPlaying) "Radyoyu kapat" else "Radyoyu aç",
                            tint = powerColor
                        )
                    }
                }
            }
        }
    }
}
