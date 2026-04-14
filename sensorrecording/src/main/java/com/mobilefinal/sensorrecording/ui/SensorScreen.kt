package com.mobilefinal.sensorrecording.ui

import android.app.Activity
import android.content.Intent
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCode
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorScreen(
    navController: NavController,
    viewModel: SensorViewModel = viewModel()
) {
    // START SENSORS
    LaunchedEffect(Unit) {
        viewModel.startSensors()
    }

    // STATE
    val ambientLight by viewModel.ambientLight.collectAsState()
    val proximity by viewModel.proximity.collectAsState()
    val latestPhoto by viewModel.latestPhoto.collectAsState()
    val qrCode by viewModel.qrCode.collectAsState()

    val success by viewModel.successMessage.collectAsState()
    val error by viewModel.errorMessage.collectAsState()

    // CAMERA LAUNCHER
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.handleCameraResult(result.data)
        }
    }

    MobileFinalTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Sensor Recording") })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ROW: Ambient Light
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Ambient Light:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("$ambientLight lux")
                    }
                }

                // ROW: Proximity
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Proximity Sensor:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Text("${if (proximity < 1.0f) "Near" else "Far"} ($proximity cm)")
                    }
                }

                // ROW: Picture Thumbnail
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("Latest Photo:", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        latestPhoto?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(120.dp).align(Alignment.CenterHorizontally)
                            )
                        } ?: Text("No photo taken yet", modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BUTTONS
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = {
                        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                        launcher.launch(intent)
                    }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Capture")
                    }

                    Button(onClick = { viewModel.takePhoto() }, enabled = latestPhoto != null) {
                        Text("Save & Send")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { viewModel.startServerAndShowQR() }) {
                        Icon(Icons.Default.QrCode, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Start Server")
                    }

                    Button(onClick = { navController.navigate("history") }) {
                        Icon(Icons.Default.History, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("History")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { viewModel.clearHistory() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear History")
                }

                // QR CODE DISPLAY
                qrCode?.let { bitmap ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Bluetooth UUID QR Code:", style = MaterialTheme.typography.labelLarge)
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier.size(200.dp)
                    )
                }

                // STATUS MESSAGES
                success?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
    }
}
