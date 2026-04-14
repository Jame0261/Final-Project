package com.mobilefinal.photogathering.bluetooth

import android.bluetooth.*
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.util.*

class BluetoothClient(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _remoteData = MutableStateFlow<String?>(null)
    val remoteData: StateFlow<String?> = _remoteData

    private var socket: BluetoothSocket? = null

    fun connectToDevice(deviceAddress: String, uuid: UUID): Boolean {
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            return false
        }

        val device = bluetoothAdapter?.getRemoteDevice(deviceAddress) ?: return false

        return try {
            socket = device.createInsecureRfcommSocketToServiceRecord(uuid)
            socket?.connect()
            _isConnected.value = true
            startReading()
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    private fun startReading() {
        Thread {
            val buffer = ByteArray(2048)
            while (_isConnected.value) {
                try {
                    val bytes = socket?.inputStream?.read(buffer) ?: -1
                    if (bytes > 0) {
                        _remoteData.value = String(buffer, 0, bytes)
                    }
                } catch (e: IOException) {
                    _isConnected.value = false
                    break
                }
            }
        }.start()
    }

    fun disconnect() {
        try {
            _isConnected.value = false
            socket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
