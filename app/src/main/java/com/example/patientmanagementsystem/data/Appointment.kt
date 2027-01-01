package com.example.patientmanagementsystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: Int,
    val doctorId: Int,
    val date: String,
    val time: String,
    val status: String = "BOOKED"
)

data class AppointmentDetails(
    val id: Int,
    val patientName: String,
    val doctorName: String,
    val date: String,
    val time: String,
    val status: String
)