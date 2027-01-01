package com.example.patientmanagementsystem.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface DoctorDao {
    @Insert
    suspend fun insert(doctor: Doctor)

    @Update
    suspend fun update(doctor: Doctor)

    @Delete
    suspend fun delete(doctor: Doctor)

    @Query("SELECT * FROM doctors ORDER BY name")
    suspend fun getAll(): List<Doctor>

    @Query("SELECT * FROM doctors WHERE id = :id")
    suspend fun getById(id: Int): Doctor?
}