package com.mobilefinal.photogathering.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mobilefinal.commontheme.MobileFinalTheme
import android.graphics.BitmapFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorScreen(
    navController: NavController,
    viewModel: SensorViewModel = viewModel()
) {
    val localLight by viewModel.localAmbientLight.collectAsState()
    val localProx by viewModel.localProximity.collectAsState()
    val remoteData by viewModel.remoteSensorData.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var deviceAddress by remember { mutableStateOf("") }
    var uuidString by remember { mutableStateOf("") }

    MobileFinalTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Photo Gathering App") }) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Connection UI
                if (!isConnected) {
                    OutlinedTextField(
                        value = deviceAddress,
                        onValueChange = { deviceAddress = it },
                        label = { Text("Remote Device Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uuidString,
                        onValueChange = { uuidString = it },
                        label = { Text("Bluetooth UUID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.connectToDevice(deviceAddress, uuidString) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pair with Device")
                    }
                } else {
                    Text("Connected to Remote Device", color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Local Sensor Data (Rows)
                Text("Local Sensors", style = MaterialTheme.typography.titleMedium)
                SensorRow("Ambient Light", "$localLight lux")
                SensorRow("Proximity", "${if (localProx < 1f) "Near" else "Far"} ($localProx)")

                // Remote Sensor Data (Requirement 2)
                remoteData?.let { data ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Remote Sensors (from ${data.deviceName})", style = MaterialTheme.typography.titleMedium)
                    Text("UUID: ${data.deviceUuid}", style = MaterialTheme.typography.labelSmall)
                    SensorRow("Remote Light", "${data.ambientLight} lux")
                    SensorRow("Remote Proximity", "${if (data.proximity < 1f) "Near" else "Far"} (${data.proximity})")
                    
                    data.photoBase64?.let { base64 ->
                        val bitmap = remember(base64) {
                            try {
                                val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (e: Exception) { null }
                        }
                        bitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Remote Photo",
                                modifier = Modifier.size(100.dp).padding(top = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Take Photo Button (Requirement 3)
                Button(
                    onClick = { viewModel.takePhotoAndSave() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isConnected
                ) {
                    Text("Capture Remote Sensor History")
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { navController.navigate("history") }) {
                        Icon(Icons.Default.History, contentDescription = null)
                        Text("History")
                    }
                    Button(
                        onClick = { viewModel.clearHistory() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("Clear")
                    }
                }

                successMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
fun SensorRow(label: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(value)
        }
    }
}
