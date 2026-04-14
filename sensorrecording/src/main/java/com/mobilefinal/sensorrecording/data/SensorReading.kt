package com.mobilefinal.sensorrecording.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "sensor_readings")
data class SensorReading(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val timestamp: Long = System.currentTimeMillis(),
    val ambientLight: Float,
    val proximity: Float,

    val photoBase64: String?,   

    val deviceName: String,
    val deviceUuid: String,
    val isRemote: Boolean = false
)

data class SensorData(
    @SerializedName("ambient_light")
    val ambientLight: Float,

    @SerializedName("proximity")
    val proximity: Float,

    @SerializedName("photo_base64")
    val photoBase64: String?,

    @SerializedName("device_name")
    val deviceName: String,

    @SerializedName("device_uuid")
    val deviceUuid: String,

    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @SerializedName("is_remote")
    val isRemote: Boolean = false
)