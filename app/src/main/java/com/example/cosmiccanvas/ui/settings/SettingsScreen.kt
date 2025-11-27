package com.example.cosmiccanvas.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cosmiccanvas.controller.ApodController
import com.example.cosmiccanvas.controller.BulkDownloadManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(controller: ApodController) {
    var updateFrequency by remember { mutableStateOf("24") }
    var wifiOnly by remember { mutableStateOf(true) }

    // Bulk Download State
    var year by remember { mutableStateOf("2023") }
    var month by remember { mutableStateOf("1") }
    val downloadStatus by controller.downloadStatus.collectAsState()

    // API Key State
    var apiKey by remember { mutableStateOf(controller.getApiKey()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Text("NASA API Key")
        OutlinedTextField(
            value = apiKey,
            onValueChange = {
                apiKey = it
                controller.updateApiKey(it)
            },
            label = { Text("Enter API Key") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Using DEMO_KEY has strict rate limits. Get a free key from api.nasa.gov",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Auto-Update Frequency (Hours)")
        OutlinedTextField(
            value = updateFrequency,
            onValueChange = { updateFrequency = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("WiFi Only")
            Switch(
                checked = wifiOnly,
                onCheckedChange = { wifiOnly = it }
            )
        }

        Button(
            onClick = {
                val freq = updateFrequency.toLongOrNull() ?: 24L
                controller.scheduleUpdates(freq, wifiOnly)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Schedule")
        }

        Divider(modifier = Modifier.padding(vertical = 24.dp))

        Text("Bulk Download (Month/Year)", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = month,
                onValueChange = { month = it },
                label = { Text("Month") },
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = year,
                onValueChange = { year = it },
                label = { Text("Year") },
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                 keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                controller.startBulkDownload(
                    year.toIntOrNull() ?: 2023,
                    month.toIntOrNull() ?: 1
                )
            },
            enabled = downloadStatus is BulkDownloadManager.DownloadStatus.Idle || downloadStatus is BulkDownloadManager.DownloadStatus.Success || downloadStatus is BulkDownloadManager.DownloadStatus.Error,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Download Archive")
        }

        Spacer(modifier = Modifier.height(8.dp))

        when(val status = downloadStatus) {
            is BulkDownloadManager.DownloadStatus.DownloadingImages -> {
                LinearProgressIndicator(
                    progress = status.progress.toFloat() / status.total.toFloat(),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Downloading: ${status.progress}/${status.total}")
            }
            is BulkDownloadManager.DownloadStatus.Zipping -> Text("Creating Zip...")
            is BulkDownloadManager.DownloadStatus.Success -> Text("Download Complete! Check Downloads folder.")
            is BulkDownloadManager.DownloadStatus.Error -> Text("Error: ${status.message}", color = MaterialTheme.colorScheme.error)
            else -> {}
        }
    }
}
