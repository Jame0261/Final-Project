package com.mobilefinal.sensorrecording.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SensorReadingDao {

    @Insert
    suspend fun insert(sensorReading: SensorReading): Long   

    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC")
    fun getAllReadings(): LiveData<List<SensorReading>>      

    @Query("SELECT * FROM sensor_readings WHERE id = :id")
    suspend fun getReadingById(id: Long): SensorReading?     

    @Query("DELETE FROM sensor_readings")
    fun clearAllReadings(): Int
}