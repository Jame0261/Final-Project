package com.mobilefinal.sensorrecording.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.mobilefinal.sensorrecording.bluetooth.BluetoothServer
import com.mobilefinal.sensorrecording.data.AppDatabase
import com.mobilefinal.sensorrecording.data.SensorData
import com.mobilefinal.sensorrecording.data.SensorReading
import com.mobilefinal.sensorrecording.network.RetrofitClient
import com.mobilefinal.sensorrecording.qr.QRCodeGenerator
import com.mobilefinal.sensorrecording.sensors.AndroidSensorManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

class SensorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.sensorReadingDao()
    private val sensorManager = AndroidSensorManager(application)
    private val qrGenerator = QRCodeGenerator()
    private val bluetoothServer = BluetoothServer(application)
    private val gson = Gson()

    val sensorReadings: LiveData<List<SensorReading>> = dao.getAllReadings()

    val ambientLight: StateFlow<Float> = sensorManager.ambientLight
    val proximity: StateFlow<Float> = sensorManager.proximity

    private val _latestPhoto = MutableStateFlow<Bitmap?>(null)
    val latestPhoto: StateFlow<Bitmap?> = _latestPhoto

    private val _qrCode = MutableStateFlow<Bitmap?>(null)
    val qrCode: StateFlow<Bitmap?> = _qrCode

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val bluetoothUuid = bluetoothServer.bluetoothUuid.toString()

    fun startSensors() {
        sensorManager.startListening()
        
        // Broadcast sensor changes via Bluetooth
        viewModelScope.launch {
            ambientLight.collect { broadcastData() }
        }
        viewModelScope.launch {
            proximity.collect { broadcastData() }
        }
    }

    private fun broadcastData() {
        if (bluetoothServer.isServerRunning.value) {
            val data = SensorData(
                ambientLight = ambientLight.value,
                proximity = proximity.value,
                photoBase64 = null, // Photos are too big to broadcast constantly, send on demand if needed
                deviceName = android.os.Build.MODEL,
                deviceUuid = bluetoothUuid,
                isRemote = false
            )
            val json = gson.toJson(data)
            bluetoothServer.connectedDevices.value.forEach { device ->
                bluetoothServer.sendData(device, json)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sensorManager.stopListening()
        bluetoothServer.stopServer()
    }

    fun startServerAndShowQR() {
        if (bluetoothServer.startServer()) {
            _qrCode.value = qrGenerator.generateQRCode(bluetoothUuid)
            _successMessage.value = "Server started. Bluetooth UUID: $bluetoothUuid"
            
            // Start accepting connections in a background thread
            viewModelScope.launch(Dispatchers.IO) {
                bluetoothServer.acceptConnections { device ->
                    viewModelScope.launch {
                        _successMessage.value = "Device connected: ${device.name ?: device.address}"
                    }
                }
            }
        } else {
            _errorMessage.value = "Failed to start Bluetooth server. Check permissions and Bluetooth state."
        }
    }

    fun handleCameraResult(data: Intent?) {
        val imageBitmap = data?.extras?.get("data") as? Bitmap
        _latestPhoto.value = imageBitmap
    }

    fun takePhoto() {
        saveCurrentReading()
    }

    private fun saveCurrentReading() {
        viewModelScope.launch {
            try {
                val photoBase64 = _latestPhoto.value?.let { bitmap ->
                    val outputStream = java.io.ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                    android.util.Base64.encodeToString(outputStream.toByteArray(), android.util.Base64.DEFAULT)
                }

                val deviceName = android.os.Build.MODEL
                val deviceUuid = bluetoothUuid

                val reading = SensorReading(
                    ambientLight = ambientLight.value,
                    proximity = proximity.value,
                    photoBase64 = photoBase64,
                    deviceName = deviceName,
                    deviceUuid = deviceUuid,
                    isRemote = false
                )

                // Save locally
                dao.insert(reading)

                // Send to server
                val sensorData = SensorData(
                    ambientLight = ambientLight.value,
                    proximity = proximity.value,
                    photoBase64 = photoBase64,
                    deviceName = deviceName,
                    deviceUuid = deviceUuid,
                    isRemote = false
                )

                val response = RetrofitClient.apiService.sendSensorData(sensorData)
                if (response.isSuccessful) {
                    _successMessage.value = "Saved locally and sent to server!"
                } else {
                    _successMessage.value = "Saved locally (server error: ${response.code()})"
                }

            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dao.clearAllReadings()
                val response = RetrofitClient.apiService.clearHistory()
                viewModelScope.launch {
                    if (response.isSuccessful) {
                        _successMessage.value = "History cleared locally and on server"
                    } else {
                        _successMessage.value = "History cleared locally (server error)"
                    }
                }
            } catch (e: Exception) {
                viewModelScope.launch {
                    _errorMessage.value = "Error clearing: ${e.message}"
                }
            }
        }
    }
}
