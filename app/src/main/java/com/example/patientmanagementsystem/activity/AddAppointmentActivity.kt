package com.example.patientmanagementsystem.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.data.Appointment
import com.example.patientmanagementsystem.data.Doctor
import com.example.patientmanagementsystem.data.Patient
import com.example.patientmanagementsystem.databinding.ActivityAddAppointmentBinding
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.launch

class AddAppointmentActivity : AppCompatActivity() {

    private var binding: ActivityAddAppointmentBinding? = null
    private var patients = listOf<Patient>()
    private var doctors = listOf<Doctor>()
    private var date = ""
    private var time = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAppointmentBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        loadChoices()
        binding?.btnDate?.setOnClickListener { pickDate() }
        binding?.btnTime?.setOnClickListener { pickTime() }
        binding?.btnBook?.setOnClickListener { book() }
    }

    private fun loadChoices() {
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@AddAppointmentActivity)
            patients = database.patientDao().getAll()
            doctors = database.doctorDao().getAll()

            binding?.spPatient?.adapter = ArrayAdapter(
                this@AddAppointmentActivity,
                android.R.layout.simple_spinner_dropdown_item,
                patients.map { it.name }
            )
            binding?.spDoctor?.adapter = ArrayAdapter(
                this@AddAppointmentActivity,
                android.R.layout.simple_spinner_dropdown_item,
                doctors.map { "${it.name} - ${it.specialization}" }
            )
        }
    }

    private fun pickDate() {
        val now = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                binding?.btnDate?.text = date
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = now.timeInMillis
        dialog.show()
    }

    private fun pickTime() {
        TimePickerDialog(
            this,
            { _, hour, minute ->
                time = String.format(Locale.US, "%02d:%02d", hour, minute)
                binding?.btnTime?.text = time
            },
            9, 0, false
        ).show()
    }

    private fun book() {
        val patient = patients.getOrNull(binding?.spPatient?.selectedItemPosition ?: -1)
        val doctor = doctors.getOrNull(binding?.spDoctor?.selectedItemPosition ?: -1)

        if (patient == null || doctor == null || date.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Choose a patient, doctor, date and time", Toast.LENGTH_SHORT).show()
            return
        }

        binding?.btnBook?.isEnabled = false
        lifecycleScope.launch {
            AppDatabase.getDatabase(this@AddAppointmentActivity).appointmentDao().insert(
                Appointment(patientId = patient.id, doctorId = doctor.id, date = date, time = time)
            )
            Toast.makeText(this@AddAppointmentActivity, "Appointment booked", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}