package com.example.patientmanagementsystem.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.data.Patient
import com.example.patientmanagementsystem.databinding.ActivityAddPatientBinding
import kotlinx.coroutines.launch
import android.view.View
import androidx.appcompat.app.AlertDialog

class AddPatientActivity : AppCompatActivity() {

    private var binding: ActivityAddPatientBinding? = null
    private var patientId = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPatientBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        binding?.btnSave?.setOnClickListener { savePatient() }

        patientId = intent.getIntExtra("patientId", 0)
        if (patientId != 0) loadPatient()
        binding?.btnDelete?.setOnClickListener { confirmDelete() }
    }

    private fun savePatient() {
        val name = binding?.etName?.text.toString().trim()
        val age = binding?.etAge?.text.toString().toIntOrNull()
        val gender = binding?.etGender?.text.toString().trim()
        val phone = binding?.etPhone?.text.toString().trim()
        val address = binding?.etAddress?.text.toString().trim()

        if (name.isEmpty() || age == null || gender.isEmpty() ||
            phone.isEmpty() || address.isEmpty()
        ) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val patient = Patient(patientId, name, age, gender, phone, address)

        lifecycleScope.launch {
            val dao = AppDatabase.getDatabase(this@AddPatientActivity).patientDao()
            if (patientId == 0) dao.insert(patient) else dao.update(patient)
            Toast.makeText(this@AddPatientActivity, "Patient saved", Toast.LENGTH_SHORT).show()
            finish()
        }


    }

    private fun loadPatient() {
        binding?.tvTitle?.text = "Patient Profile"
        binding?.btnDelete?.visibility = View.VISIBLE

        lifecycleScope.launch {
            val patient = AppDatabase.getDatabase(this@AddPatientActivity)
                .patientDao().getById(patientId) ?: return@launch
            binding?.etName?.setText(patient.name)
            binding?.etAge?.setText(patient.age.toString())
            binding?.etGender?.setText(patient.gender)
            binding?.etPhone?.setText(patient.phone)
            binding?.etAddress?.setText(patient.address)
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setMessage("Delete this patient?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    val dao = AppDatabase.getDatabase(this@AddPatientActivity).patientDao()
                    dao.getById(patientId)?.let { dao.delete(it) }
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}