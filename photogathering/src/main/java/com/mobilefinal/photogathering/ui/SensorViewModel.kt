package com.mobilefinal.photogathering.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.mobilefinal.photogathering.bluetooth.BluetoothClient
import com.mobilefinal.photogathering.data.AppDatabase
import com.mobilefinal.photogathering.data.SensorData
import com.mobilefinal.photogathering.data.SensorReading
import com.mobilefinal.photogathering.sensors.AndroidSensorManager
import com.mobilefinal.photogathering.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

class SensorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.sensorReadingDao()
    private val bluetoothClient = BluetoothClient(application)
    private val localSensorManager = AndroidSensorManager(application)
    private val gson = Gson()

    val sensorReadings: LiveData<List<SensorReading>> = dao.getAllReadings()

    // Local Sensors
    val localAmbientLight: StateFlow<Float> = localSensorManager.ambientLight
    val localProximity: StateFlow<Float> = localSensorManager.proximity

    // Remote Sensors
    private val _remoteSensorData = MutableStateFlow<SensorData?>(null)
    val remoteSensorData: StateFlow<SensorData?> = _remoteSensorData

    val isConnected = bluetoothClient.isConnected

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage

    init {
        localSensorManager.startListening()
        viewModelScope.launch {
            bluetoothClient.remoteData.collect { json ->
                json?.let {
                    try {
                        _remoteSensorData.value = gson.fromJson(it, SensorData::class.java)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun connectToDevice(deviceAddress: String, uuidString: String) {
        viewModelScope.launch {
            try {
                val uuid = UUID.fromString(uuidString)
                if (bluetoothClient.connectToDevice(deviceAddress, uuid)) {
                    _successMessage.value = "Connected to remote device"
                } else {
                    _successMessage.value = "Connection failed"
                }
            } catch (e: Exception) {
                _successMessage.value = "Invalid UUID"
            }
        }
    }

    fun takePhotoAndSave() {
        val remoteData = _remoteSensorData.value
        
        viewModelScope.launch {
            try {
                // Save Local Reading
                val localReading = SensorReading(
                    ambientLight = localAmbientLight.value,
                    proximity = localProximity.value,
                    photoBase64 = null,
                    deviceName = android.os.Build.MODEL,
                    deviceUuid = "Local",
                    isRemote = false
                )
                dao.insert(localReading)

                // Save Remote Reading (if connected)
                remoteData?.let {
                    val remoteReading = SensorReading(
                        ambientLight = it.ambientLight,
                        proximity = it.proximity,
                        photoBase64 = it.photoBase64,
                        deviceName = it.deviceName,
                        deviceUuid = it.deviceUuid,
                        isRemote = true
                    )
                    dao.insert(remoteReading)
                    
                    // Send remote data to server
                    RetrofitClient.apiService.sendSensorData(it)
                }

                _successMessage.value = "Readings saved locally and remote data sent to server!"
            } catch (e: Exception) {
                _successMessage.value = "Error: ${e.message}"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dao.clearAllReadings()
                RetrofitClient.apiService.clearHistory()
                viewModelScope.launch {
                    _successMessage.value = "History cleared locally and on server"
                }
            } catch (e: Exception) {
                viewModelScope.launch {
                    _successMessage.value = "History cleared locally (server error)"
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        localSensorManager.stopListening()
        bluetoothClient.disconnect()
    }
}
