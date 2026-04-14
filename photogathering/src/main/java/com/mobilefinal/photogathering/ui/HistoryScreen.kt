package com.mobilefinal.photogathering.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mobilefinal.commontheme.MobileFinalTheme
import com.mobilefinal.photogathering.data.SensorReading
import java.text.SimpleDateFormat
import java.util.*

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun HistoryScreen(
    navController: NavController,
    viewModel: SensorViewModel = viewModel()
) {
    val sensorReadings by viewModel.sensorReadings.observeAsState(emptyList())
    val selectedReadingState = remember { mutableStateOf<SensorReading?>(null) }
    val selectedReading = selectedReadingState.value

    MobileFinalTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("History") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(sensorReadings) { reading ->
                        HistoryItem(
                            reading = reading,
                            onClick = { selectedReadingState.value = reading }
                        )
                    }
                }
            }
        }

        selectedReading?.let { reading ->
            val bitmap = remember(reading.photoBase64) {
                try {
                    val bytes = android.util.Base64.decode(
                        reading.photoBase64,
                        android.util.Base64.DEFAULT
                    )
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (_: Exception) {
                    null
                }
            }

            AlertDialog(
                onDismissRequest = { selectedReadingState.value = null },
                title = { Text("Reading Details") },
                text = {
                    Column {
                        Text("Timestamp: ${formatTimestamp(reading.timestamp)}")
                        Text("Device: ${reading.deviceName}")
                        Text("UUID: ${reading.deviceUuid}")
                        Text("Type: ${if (reading.isRemote) "Remote" else "Local"}")
                        Text("Light: ${reading.ambientLight}")
                        Text("Proximity: ${reading.proximity}")

                        bitmap?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Photo",
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedReadingState.value = null }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryItem(
    reading: SensorReading,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = reading.deviceName, fontWeight = FontWeight.Bold)
            Text("Type: ${if (reading.isRemote) "Remote" else "Local"}")
            Text("Light: ${reading.ambientLight} | Prox: ${reading.proximity}")
            Text(text = formatTimestamp(reading.timestamp), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
