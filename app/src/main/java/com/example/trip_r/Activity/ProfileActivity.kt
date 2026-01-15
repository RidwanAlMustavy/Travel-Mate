package com.example.trip_r.Activity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.trip_r.R
import com.example.trip_r.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference
    private val storage = FirebaseStorage.getInstance().reference

    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGenderSpinner()
        loadCurrentUserData()


        binding.backBtn.setOnClickListener { finish() }
        binding.editImageBtn.setOnClickListener { pickImage() }
        binding.updateBtn.setOnClickListener { updateProfile() }
        binding.logoutBtn.setOnClickListener { showLogoutDialog() }
    }

    private fun setupGenderSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Male", "Female", "Other")
        )
        binding.genderSpinner.adapter = adapter
    }

    private fun loadCurrentUserData() {
        val uid = auth.currentUser?.uid ?: return
        binding.profileProgressBar.visibility = View.VISIBLE

        db.child("Users").child(uid).get().addOnSuccessListener { snapshot ->
            binding.profileProgressBar.visibility = View.GONE
            if (snapshot.exists()) {
                val name = snapshot.child("name").value?.toString() ?: ""
                val phone = snapshot.child("phone").value?.toString() ?: ""
                val gender = snapshot.child("gender").value?.toString() ?: "Male"
                val imageUrl = snapshot.child("profileImage").value?.toString()

                // Set Text
                binding.nameEt.setText(name)
                binding.mobileEt.setText(phone)

                // Set Spinner
                val pos = (binding.genderSpinner.adapter as ArrayAdapter<String>).getPosition(gender)
                binding.genderSpinner.setSelection(if (pos >= 0) pos else 0)

                // Set Image
                if (!imageUrl.isNullOrEmpty()) {
                    Glide.with(this)
                        .load(imageUrl)
                        .placeholder(R.drawable.profile)
                        .into(binding.profileImage)
                }
            }
        }.addOnFailureListener {
            binding.profileProgressBar.visibility = View.GONE
            Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show()
        }
    }


    private fun updateProfile() {
        val uid = auth.currentUser?.uid ?: return
        val name = binding.nameEt.text.toString().trim()
        val phone = binding.mobileEt.text.toString().trim()
        val gender = binding.genderSpinner.selectedItem.toString()

        if (name.isEmpty()) {
            binding.nameEt.error = "Name cannot be empty"
            return
        }

        binding.profileProgressBar.visibility = View.VISIBLE

        val updates = mapOf(
            "name" to name,
            "phone" to phone,
            "gender" to gender
        )

        db.child("Users").child(uid).updateChildren(updates)
            .addOnSuccessListener {
                if (imageUri != null) {
                    uploadImageToStorage(uid)
                } else {
                    binding.profileProgressBar.visibility = View.GONE
                    Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                binding.profileProgressBar.visibility = View.GONE
                Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uploadImageToStorage(uid: String) {
        val ref = storage.child("profileImages/$uid.jpg")
        imageUri?.let { uri ->
            ref.putFile(uri).continueWithTask { task ->
                if (!task.isSuccessful) task.exception?.let { throw it }
                ref.downloadUrl
            }.addOnCompleteListener { task ->
                binding.profileProgressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    val downloadUri = task.result.toString()
                    db.child("Users").child(uid).child("profileImage").setValue(downloadUri)
                    Toast.makeText(this, "Profile & Photo Updated", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to exit your account?")
            .setPositiveButton("Logout") { _, _ ->
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)

                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private val imagePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            imageUri = it.data?.data
            binding.profileImage.setImageURI(imageUri)
        }
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        imagePicker.launch(intent)
    }
}