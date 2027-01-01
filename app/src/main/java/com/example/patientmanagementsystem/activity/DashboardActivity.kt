package com.example.patientmanagementsystem.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.databinding.ActivityDashboardBinding
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private var binding: ActivityDashboardBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        binding?.btnPatients?.setOnClickListener {
            startActivity(Intent(this, PatientListActivity::class.java))
        }
        binding?.btnDoctors?.setOnClickListener {
            startActivity(Intent(this, DoctorListActivity::class.java))
        }
        binding?.btnBook?.setOnClickListener {
            startActivity(Intent(this, AddAppointmentActivity::class.java))
        }
        binding?.btnAppointments?.setOnClickListener {
            startActivity(Intent(this, AppointmentListActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@DashboardActivity)
            val patients = database.patientDao().getAll().size
            val doctors = database.doctorDao().getAll().size
            val appointments = database.appointmentDao().getAll().size

            binding?.tvPatients?.text = "Total patients: $patients"
            binding?.tvDoctors?.text = "Total doctors: $doctors"
            binding?.tvAppointments?.text = "Total appointments: $appointments"
        }
    }
}