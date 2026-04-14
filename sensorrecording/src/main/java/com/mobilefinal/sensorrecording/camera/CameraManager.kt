package com.mobilefinal.sensorrecording.camera

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.Base64

class CameraManager(private val context: Context) {
    
    private val _latestPhoto = MutableStateFlow<Bitmap?>(null)
    val latestPhoto: StateFlow<Bitmap?> = _latestPhoto
    
    private var currentPhotoPath: String? = null
    
    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "SensorRecording")
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        
        return File(storageDir, "JPEG_${timeStamp}_.jpg").also {
            currentPhotoPath = it.absolutePath
        }
    }
    
    fun getPhotoUri(): Uri {
        val file = createImageFile()
        return FileProvider.getUriForFile(
            context,
            "com.mobilefinal.sensorrecording.fileprovider",
            file
        )
    }
    
    fun handleCameraResult(data: Intent?) {
        currentPhotoPath?.let { path ->
            try {
                val bitmap = BitmapFactory.decodeFile(path)
                _latestPhoto.value = bitmap
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.getEncoder().encodeToString(byteArray)
    }
    
    fun clearPhoto() {
        _latestPhoto.value = null
        currentPhotoPath = null
    }
}
