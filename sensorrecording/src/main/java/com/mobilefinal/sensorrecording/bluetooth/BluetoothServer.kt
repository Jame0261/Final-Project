package com.mobilefinal.sensorrecording.bluetooth

import android.bluetooth.*
import android.content.Context
import android.content.pm.PackageManager
import android.os.ParcelUuid
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.util.*

class BluetoothServer(private val context: Context) {
    
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }
    
    private val _isServerRunning = MutableStateFlow(false)
    val isServerRunning: StateFlow<Boolean> = _isServerRunning
    
    private val _connectedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val connectedDevices: StateFlow<List<BluetoothDevice>> = _connectedDevices
    
    private var serverSocket: BluetoothServerSocket? = null
    private val connectedSockets = mutableListOf<BluetoothSocket>()
    
    private val appUuid = UUID.randomUUID()
    val bluetoothUuid: UUID get() = appUuid
    
    fun hasPermissions(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            android.Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED &&
        ActivityCompat.checkSelfPermission(
            context,
            android.Manifest.permission.BLUETOOTH_ADVERTISE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun startServer(): Boolean {
        if (!hasPermissions()) return false
        
        bluetoothAdapter?.let { adapter ->
            if (!adapter.isEnabled) return false
            
            return try {
                serverSocket = adapter.listenUsingInsecureRfcommWithServiceRecord(
                    "SensorRecording",
                    appUuid
                )
                _isServerRunning.value = true
                true
            } catch (e: IOException) {
                e.printStackTrace()
                false
            }
        }
        return false
    }
    
    fun stopServer() {
        try {
            connectedSockets.forEach { it.close() }
            connectedSockets.clear()
            serverSocket?.close()
            _isServerRunning.value = false
            _connectedDevices.value = emptyList()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    
    fun acceptConnections(onDeviceConnected: (BluetoothDevice) -> Unit) {
        serverSocket?.let { socket ->
            while (_isServerRunning.value) {
                try {
                    val clientSocket = socket.accept()
                    val device = clientSocket.remoteDevice
                    connectedSockets.add(clientSocket)
                    
                    val currentDevices = _connectedDevices.value.toMutableList()
                    if (!currentDevices.any { it.address == device.address }) {
                        currentDevices.add(device)
                        _connectedDevices.value = currentDevices
                    }
                    
                    onDeviceConnected(device)
                } catch (e: IOException) {
                    if (_isServerRunning.value) {
                        e.printStackTrace()
                    }
                    break
                }
            }
        }
    }
    
    fun sendData(device: BluetoothDevice, data: String): Boolean {
        val socket = connectedSockets.find { it.remoteDevice.address == device.address }
        return try {
            socket?.outputStream?.let { output ->
                output.write(data.toByteArray())
                output.flush()
                true
            } ?: false
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }
}
