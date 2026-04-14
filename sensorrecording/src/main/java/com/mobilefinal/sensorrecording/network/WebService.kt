package com.mobilefinal.sensorrecording.network

import com.mobilefinal.sensorrecording.data.SensorData
import retrofit2.Response
import retrofit2.http.*

data class ApiResponse(
    val success: Boolean,
    val message: String
)

data class PhotoResponse(
    val id: String,
    val timestamp: Long,
    val deviceName: String,
    val ambientLight: Float,
    val proximity: Float,
    val photoBase64: String
)

interface ApiService {
    @POST("/api/sensor-data")
    suspend fun sendSensorData(@Body data: SensorData): Response<ApiResponse>
    
    @GET("/api/photos")
    suspend fun getPhotos(): Response<List<PhotoResponse>>
    
    @DELETE("/api/clear-history")
    suspend fun clearHistory(): Response<ApiResponse>
}

object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.100:8080/" // Update with actual server IP
    
    val apiService: ApiService by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
