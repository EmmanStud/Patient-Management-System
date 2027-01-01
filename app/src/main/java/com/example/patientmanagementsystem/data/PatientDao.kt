package com.example.patientmanagementsystem.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PatientDao {
    @Insert
    suspend fun insert(patient: Patient)

    @Update
    suspend fun update(patient: Patient)

    @Delete
    suspend fun delete(patient: Patient)

    @Query("SELECT * FROM patients ORDER BY name")
    suspend fun getAll(): List<Patient>

    @Query("SELECT * FROM patients WHERE name LIKE '%' || :text || '%' ORDER BY name")
    suspend fun search(text: String): List<Patient>

    @Query("SELECT * FROM patients WHERE id = :id")
    suspend fun getById(id: Int): Patient?
}