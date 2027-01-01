package com.example.patientmanagementsystem.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.data.Doctor
import com.example.patientmanagementsystem.databinding.ActivityAddDoctorBinding
import kotlinx.coroutines.launch

class AddDoctorActivity : AppCompatActivity() {

    private var binding: ActivityAddDoctorBinding? = null
    private var doctorId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDoctorBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        doctorId = intent.getIntExtra("doctorId", 0)
        if (doctorId != 0) loadDoctor()

        binding?.btnSave?.setOnClickListener { saveDoctor() }
        binding?.btnDelete?.setOnClickListener { confirmDelete() }
    }

    private fun dao() = AppDatabase.getDatabase(this).doctorDao()

    private fun loadDoctor() {
        binding?.tvTitle?.text = "Doctor Profile"
        binding?.btnDelete?.visibility = View.VISIBLE

        lifecycleScope.launch {
            val doctor = dao().getById(doctorId) ?: return@launch
            binding?.etName?.setText(doctor.name)
            binding?.etSpecialization?.setText(doctor.specialization)
            binding?.etPhone?.setText(doctor.phone)
        }
    }

    private fun saveDoctor() {
        val name = binding?.etName?.text.toString().trim()
        val specialization = binding?.etSpecialization?.text.toString().trim()
        val phone = binding?.etPhone?.text.toString().trim()

        if (name.isEmpty() || specialization.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val doctor = Doctor(doctorId, name, specialization, phone)

        lifecycleScope.launch {
            if (doctorId == 0) dao().insert(doctor) else dao().update(doctor)
            Toast.makeText(this@AddDoctorActivity, "Doctor saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setMessage("Delete this doctor?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    dao().getById(doctorId)?.let { dao().delete(it) }
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}