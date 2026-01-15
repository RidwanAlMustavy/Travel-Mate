package com.example.trip_r.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trip_r.Adapters.TripsAdapter
import com.example.trip_r.Model.Trip
import com.example.trip_r.databinding.ActivityResultBinding
import com.google.firebase.database.*

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var database: FirebaseDatabase
    private var fromLocation: String = ""
    private var toLocation: String = ""
    private var passenger: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()


        fromLocation = intent.getStringExtra("from") ?: ""
        toLocation = intent.getStringExtra("to") ?: ""
        passenger = intent.getIntExtra("passenger", 1)

        binding.backBtn.setOnClickListener { finish() }

        fetchTrips()
    }

    private fun fetchTrips() {
        binding.progressBar.visibility = View.VISIBLE

        val tripsRef = database.getReference("Trips")
        tripsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tripList = ArrayList<Trip>()

                if (snapshot.exists()) {
                    for (data in snapshot.children) {
                        val trip = data.getValue(Trip::class.java)
                        if (trip != null) {

                            if (trip.from == fromLocation && trip.to == toLocation) {
                                tripList.add(trip)
                            }
                        }
                    }
                }

                binding.progressBar.visibility = View.GONE

                if (tripList.isEmpty()) {
                    binding.noTripsTxt.visibility = View.VISIBLE
                    binding.tripsRecyclerView.visibility = View.GONE
                } else {
                    binding.noTripsTxt.visibility = View.GONE
                    binding.tripsRecyclerView.visibility = View.VISIBLE
                    binding.tripsRecyclerView.layoutManager =
                        LinearLayoutManager(this@ResultActivity)
                    binding.tripsRecyclerView.adapter = TripsAdapter(tripList, passenger)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(
                    this@ResultActivity,
                    "Failed to load trips: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}
