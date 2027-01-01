package com.example.patientmanagementsystem.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.databinding.ActivityPatientListBinding
import kotlinx.coroutines.launch

class PatientListActivity : AppCompatActivity() {

    private var binding: ActivityPatientListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientListBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        binding?.btnAdd?.setOnClickListener {
            startActivity(Intent(this, AddPatientActivity::class.java))
        }
        binding?.etSearch?.doAfterTextChanged { loadPatients() }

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
        loadPatients()
    }

    private fun loadPatients() {
        val text = binding?.etSearch?.text.toString().trim()

        lifecycleScope.launch {
            val patients = AppDatabase.getDatabase(this@PatientListActivity)
                .patientDao()
                .search(text)
            val rows = patients.map { "${it.name}, ${it.age} (${it.phone})" }
            binding?.listPatients?.adapter = ArrayAdapter(
                this@PatientListActivity,
                android.R.layout.simple_list_item_1,
                rows
            )

            binding?.listPatients?.setOnItemClickListener { _, _, position, _ ->
                val intent = Intent(this@PatientListActivity, AddPatientActivity::class.java)
                intent.putExtra("patientId", patients[position].id)
                startActivity(intent)
            }
        }
    }
}