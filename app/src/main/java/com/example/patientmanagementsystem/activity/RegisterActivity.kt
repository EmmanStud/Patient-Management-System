
package com.example.patientmanagementsystem.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.patientmanagementsystem.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.txtLogin.setOnClickListener {
            finish()
        }
    }

    private fun registerUser() {

        val name = binding.edtName.text.toString().trim()
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()
        val confirmPassword = binding.edtConfirmPassword.text.toString()

        if (name.isEmpty() || email.isEmpty() ||
            password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()

        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()

        } else if (password.length < 6) {

            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()

        } else if (password != confirmPassword) {

            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()

        } else {

            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
        }
    }
}
