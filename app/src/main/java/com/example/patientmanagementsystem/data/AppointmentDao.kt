package com.example.patientmanagementsystem.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AppointmentDao {
    @Insert
    suspend fun insert(appointment: Appointment)

    @Query("UPDATE appointments SET status = 'CANCELLED' WHERE id = :id")
    suspend fun cancel(id: Int)

    @Query(
        """
        SELECT a.id, COALESCE(p.name, 'Deleted patient') AS patientName,
               COALESCE(d.name, 'Deleted doctor') AS doctorName,
               a.date, a.time, a.status
        FROM appointments a
        LEFT JOIN patients p ON p.id = a.patientId
        LEFT JOIN doctors d ON d.id = a.doctorId
        ORDER BY a.date, a.time
        """
    )
    suspend fun getAll(): List<AppointmentDetails>
}