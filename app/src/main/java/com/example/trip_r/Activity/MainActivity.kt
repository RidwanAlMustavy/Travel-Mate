package com.example.trip_r.Activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.trip_r.Adapters.RecommendedAdapter
import com.example.trip_r.Adapters.UpcomingTripsAdapter
import com.example.trip_r.R
import com.example.trip_r.ViewModel.MainViewModel
import com.example.trip_r.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()


        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }


        loadUserData(currentUser.uid)


        setupCategoryListener()
        setupProfileNavigation()
        observeViewModel()
    }

    private fun loadUserData(uid: String) {
        val userRef = database.getReference("Users").child(uid)


        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {

                    val name = snapshot.child("name").value?.toString() ?: "User"
                    val profileImageUrl = snapshot.child("profileImage").value?.toString()


                    binding.textView3.text = name

                    if (!profileImageUrl.isNullOrEmpty()) {
                        Glide.with(this@MainActivity)
                            .load(profileImageUrl)
                            .placeholder(R.drawable.profile)
                            .into(binding.imageView2)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupProfileNavigation() {

        binding.textView3.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        binding.imageView2.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.textView12.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupCategoryListener() {
        binding.cat1.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java).putExtra("cat", "1"))
        }
        binding.cat2.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java).putExtra("cat", "2"))
        }
        binding.cat3.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java).putExtra("cat", "3"))
        }
        binding.cat4.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java).putExtra("cat", "4"))
        }
    }

    private fun observeViewModel() {

        viewModel.upcomingTrips.observe(this) { list ->
            binding.progressBarUpcoming.visibility = View.GONE
            binding.viewUpcoming.apply {
                layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
                adapter = UpcomingTripsAdapter(list)
            }
        }


        viewModel.recommendedPlaces.observe(this) { list ->
            binding.progressBarRecommended.visibility = View.GONE
            binding.viewRecommended.apply {
                layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
                adapter = RecommendedAdapter(list)
            }
        }
    }
}