package com.example.siriusaihaber.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import com.example.siriusaihaber.data.local.SettingsManager
import com.example.siriusaihaber.data.models.NewsCategoryNormalizer
import com.example.siriusaihaber.ui.viewmodel.HaberViewModel
import com.example.siriusaihaber.util.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HaberViewModel,
    onBackClick: () -> Unit
) {
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val darkModeEnabled by viewModel.isDarkMode.collectAsState()
    val notificationInterval by viewModel.notificationIntervalMinutes.collectAsState()
    val notificationSource by viewModel.notificationSource.collectAsState()
    val notificationCategory by viewModel.notificationCategory.collectAsState()
    val sources by viewModel.sources.collectAsState()
    val categories by viewModel.categories.collectAsState()
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    val context = LocalContext.current
    val notificationHelper = remember(context) { NotificationHelper(context) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.updateNotifications(granted)
    }
    val intervalOptions = remember {
        listOf(
            60 to "Saatte en fazla 1",
            180 to "3 saatte en fazla 1",
            360 to "6 saatte en fazla 1",
            720 to "12 saatte en fazla 1",
            1440 to "Günde en fazla 1"
        )
    }
    val sourceOptions = remember(sources) {
        listOf(SettingsManager.ALL_SOURCES) + sources
            .filterNot { it == "Hepsi" }
            .distinct()
    }
    val categoryOptions = remember(categories) {
        listOf(SettingsManager.ALL_CATEGORIES) + categories
            .filterNot { it == NewsCategoryNormalizer.ALL }
            .distinct()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SettingsSectionTitle("Genel")
                SettingsSwitchItem(
                    title = "Bildirimler",
                    subtitle = "Son haber panelini ve sistem bildirimlerini etkinleştir",
                    checked = notificationsEnabled,
                    onCheckedChange = { enabled ->
                        if (
                            enabled &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !notificationHelper.canPostNotifications()
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.updateNotifications(enabled)
                        }
                    }
                )
                SettingsDropdownItem(
                    title = "Bildirim Sıklığı",
                    subtitle = "Her haber için bildirim gönderilmez",
                    value = intervalOptions.firstOrNull { it.first == notificationInterval }?.second
                        ?: "3 saatte en fazla 1",
                    options = intervalOptions.map { it.second },
                    enabled = notificationsEnabled,
                    onOptionSelected = { label ->
                        intervalOptions.firstOrNull { it.second == label }?.let {
                            viewModel.updateNotificationInterval(it.first)
                        }
                    }
                )
                SettingsDropdownItem(
                    title = "Bildirim Kaynağı",
                    subtitle = "Yalnızca seçili kaynaktan haber bildir",
                    value = notificationSource,
                    options = sourceOptions,
                    enabled = notificationsEnabled,
                    onOptionSelected = { viewModel.updateNotificationSource(it) }
                )
                SettingsDropdownItem(
                    title = "Bildirim Kategorisi",
                    subtitle = "Yalnızca seçili haber türünü bildir",
                    value = notificationCategory,
                    options = categoryOptions,
                    enabled = notificationsEnabled,
                    onOptionSelected = { viewModel.updateNotificationCategory(it) }
                )
                SettingsSwitchItem(
                    title = "Karanlık Mod",
                    subtitle = "Uygulama temasını değiştir",
                    checked = darkModeEnabled,
                    onCheckedChange = { viewModel.updateDarkMode(it) }
                )
            }
            
            item { Spacer(modifier = Modifier.height(16.dp)) }
            
            item {
                SettingsSectionTitle("Uygulama")
                SettingsClickItem(
                    title = "Versiyon",
                    value = "2.1.0",
                    onClick = {
                        infoDialog = "Versiyon" to "Sirius AI Haber 2.1.0"
                    }
                )
                SettingsClickItem(
                    title = "Lisanslar",
                    onClick = {
                        infoDialog = "Lisanslar" to "Uygulama AndroidX, Jetpack Compose, Room, Coil, Supabase, Ktor ve Google Mobile Ads açık kaynak/SDK bileşenlerini kullanır."
                    }
                )
                SettingsClickItem(
                    title = "Gizlilik Politikası",
                    onClick = {
                        infoDialog = "Gizlilik Politikası" to "Sirius AI Haber; haberleri göstermek, bildirim tercihlerini uygulamak, arama geçmişini ve yer imlerini cihazda saklamak için çalışır. Haber cache'i çevrimdışı kullanım için tutulur ve kullanıcı tarafından temizlenebilir."
                    }
                )
            }
        }
    }

    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("Tamam")
                }
            },
            title = { Text(title) },
            text = { Text(body) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsDropdownItem(
    title: String,
    subtitle: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                shape = MaterialTheme.shapes.medium
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
    )
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsClickItem(
    title: String,
    value: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 16.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
