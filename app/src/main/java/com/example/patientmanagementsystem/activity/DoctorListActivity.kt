package com.example.patientmanagementsystem.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.databinding.ActivityDoctorListBinding
import kotlinx.coroutines.launch

class DoctorListActivity : AppCompatActivity() {

    private var binding: ActivityDoctorListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorListBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        binding?.btnAdd?.setOnClickListener {
            startActivity(Intent(this, AddDoctorActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadDoctors()
    }

    private fun loadDoctors() {
        lifecycleScope.launch {
            val doctors = AppDatabase.getDatabase(this@DoctorListActivity)
                .doctorDao()
                .getAll()
            val rows = doctors.map { "${it.name} - ${it.specialization}" }

            binding?.listDoctors?.adapter = ArrayAdapter(
                this@DoctorListActivity,
                android.R.layout.simple_list_item_1,
                rows
            )
            binding?.listDoctors?.setOnItemClickListener { _, _, position, _ ->
                val intent = Intent(this@DoctorListActivity, AddDoctorActivity::class.java)
                intent.putExtra("doctorId", doctors[position].id)
                startActivity(intent)
            }
        }
    }
}