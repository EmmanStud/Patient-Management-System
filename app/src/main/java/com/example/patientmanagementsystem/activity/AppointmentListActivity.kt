package com.example.patientmanagementsystem.activity

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientmanagementsystem.data.AppDatabase
import com.example.patientmanagementsystem.databinding.ActivityAppointmentListBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class AppointmentListActivity : AppCompatActivity() {

    private var binding: ActivityAppointmentListBinding? = null
    private var showHistory = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentListBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        binding?.btnToggle?.setOnClickListener {
            showHistory = !showHistory
            loadAppointments()
        }
    }

    override fun onResume() {
        super.onResume()
        loadAppointments()
    }

    private fun dao() = AppDatabase.getDatabase(this).appointmentDao()

    private fun loadAppointments() {
        binding?.tvTitle?.text = if (showHistory) "Appointment History" else "Upcoming Appointments"
        binding?.btnToggle?.text = if (showHistory) "Show Upcoming" else "Show History"

        lifecycleScope.launch {
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val shown = dao().getAll().filter {
                val upcoming = it.status == "BOOKED" && "${it.date} ${it.time}" >= now
                upcoming != showHistory
            }
            val rows = shown.map {
                val label = when {
                    it.status == "CANCELLED" -> "CANCELLED"
                    showHistory -> "PAST"
                    else -> "BOOKED"
                }
                "${it.patientName} with ${it.doctorName}\n${it.date} ${it.time} - $label"
            }

            binding?.listAppointments?.adapter = ArrayAdapter(
                this@AppointmentListActivity,
                android.R.layout.simple_list_item_1,
                rows
            )
            binding?.listAppointments?.setOnItemClickListener { _, _, position, _ ->
                if (!showHistory) confirmCancel(shown[position].id)
            }
        }
    }

    private fun confirmCancel(id: Int) {
        AlertDialog.Builder(this)
            .setMessage("Cancel this appointment?")
            .setPositiveButton("Yes, cancel it") { _, _ ->
                lifecycleScope.launch {
                    dao().cancel(id)
                    loadAppointments()
                }
            }
            .setNegativeButton("Keep it", null)
            .show()
    }
}