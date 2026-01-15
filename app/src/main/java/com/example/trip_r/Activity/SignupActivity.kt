package com.example.trip_r.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.trip_r.Model.User
import com.example.trip_r.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.signupBtn.setOnClickListener {
            registerUser()
        }

        binding.loginTxt.setOnClickListener {
            finish()

        }
    }

    private fun registerUser() {
        val name = binding.nameEdt.text.toString().trim()
        val email = binding.emailEdt.text.toString().trim()
        val password = binding.passwordEdt.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEdt.text.toString().trim()
        val phone = binding.phoneEdt.text.toString().trim()

        // Check Name
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate password strength
        if (!isStrongPassword(password)) {
            Toast.makeText(
                this,
                "Password must include upper, lower, number & symbol (8+ chars)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Confirm password
        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate phone
        if (!isValidPhone(phone)) {
            Toast.makeText(this, "Phone must be exactly 11 digits", Toast.LENGTH_SHORT).show()
            return
        }

        // Get selected gender
        val genderId = binding.genderGroup.checkedRadioButtonId
        if (genderId == -1) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show()
            return
        }
        val gender = findViewById<RadioButton>(genderId).text.toString()

        // Create Firebase user
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Save user profile in Firebase Database
                    val uid = auth.currentUser!!.uid
                    val user = User(name, email, phone, gender)

                    FirebaseDatabase.getInstance()
                        .getReference("Users")
                        .child(uid)
                        .setValue(user)
                        .addOnCompleteListener { dbTask ->
                            if (dbTask.isSuccessful) {
                                Toast.makeText(
                                    this,
                                    "Account created successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(
                                    this,
                                    "Account created successfully",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                } else {
                    Toast.makeText(
                        this,
                        task.exception?.localizedMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun isStrongPassword(password: String): Boolean {
        return password.length >= 8 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isLowerCase() } &&
                password.any { it.isDigit() } &&
                password.any { !it.isLetterOrDigit() }
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.length == 11 && phone.all { it.isDigit() }
    }
}
