package com.example.trip_r.Activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.trip_r.Model.Location
import com.example.trip_r.R
import com.example.trip_r.databinding.ActivitySearchBinding
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private var adultPassenger = 1
    private val dateFormat = SimpleDateFormat("d MMM, yyyy", Locale.ENGLISH)
    private val calendar = Calendar.getInstance()
    private lateinit var database: FirebaseDatabase
    private var category: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()

        initLocation()
        initPassengers()
        initDatePickup()
        setVariable()
    }

    private fun setVariable() {
        binding.apply {
            backBtn.setOnClickListener { finish() }

            category = intent.getStringExtra("cat") ?: ""
            when (category) {
                "1" -> {
                    logoImg.setImageResource(R.drawable.train)
                    mainLayout.setBackgroundResource(R.drawable.gradient_bg_green)
                }
                "2" -> {
                    logoImg.setImageResource(R.drawable.airplane)
                    mainLayout.setBackgroundResource(R.drawable.gradient_bg_blue)
                }
                "3" -> {
                    logoImg.setImageResource(R.drawable.boat)
                    mainLayout.setBackgroundResource(R.drawable.gradient_bg_purple)
                }
                "4" -> {
                    logoImg.setImageResource(R.drawable.bus)
                    mainLayout.setBackgroundResource(R.drawable.gradient_bg_orange)
                }
            }

            searchBtn.setOnClickListener {

                if (adultPassenger > 4) {
                    Toast.makeText(
                        this@SearchActivity,
                        "Maximum 4 tickets allowed per booking",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val fromLocation = fromSp.selectedItem as Location
                val toLocation = toSp.selectedItem as Location

                if (fromLocation.Name == toLocation.Name) {
                    Toast.makeText(
                        this@SearchActivity,
                        "From and To location cannot be same",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val intent = Intent(this@SearchActivity, ResultActivity::class.java)
                intent.putExtra("from", fromLocation.Name)
                intent.putExtra("to", toLocation.Name)
                intent.putExtra("date", departureDateTxt.text.toString())
                intent.putExtra("passenger", adultPassenger)
                startActivity(intent)
            }
        }
    }

    private fun initDatePickup() {
        val today = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

        binding.apply {
            departureDateTxt.text = dateFormat.format(today.time)
            returnDateTxt.text = dateFormat.format(tomorrow.time)

            departureDateTxt.setOnClickListener { showDatePickerDialog(departureDateTxt) }
            returnDateTxt.setOnClickListener { showDatePickerDialog(returnDateTxt) }
        }
    }

    private fun showDatePickerDialog(text: TextView) {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, y, m, d ->
                calendar.set(y, m, d)
                text.text = dateFormat.format(calendar.time)
            },
            year, month, day
        ).show()
    }

    private fun initPassengers() {
        binding.apply {
            adultTxt.text = "$adultPassenger Adult"
            plusAdultBtn.setOnClickListener {
                if (adultPassenger < 4) {
                    adultPassenger++
                    adultTxt.text = "$adultPassenger Adult"
                }
            }
            minusAdultBtn.setOnClickListener {
                if (adultPassenger > 1) {
                    adultPassenger--
                    adultTxt.text = "$adultPassenger Adult"
                }
            }
        }
    }

    private fun initLocation() {
        binding.progressBarFrom.visibility = View.VISIBLE
        binding.progressBarTo.visibility = View.VISIBLE

        val myRef = database.getReference("Locations")
        val list = ArrayList<Location>()

        myRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (data in snapshot.children) {
                        data.getValue(Location::class.java)?.let { list.add(it) }
                    }

                    val adapter = ArrayAdapter(this@SearchActivity, R.layout.sp_item, list)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    binding.fromSp.adapter = adapter
                    binding.toSp.adapter = adapter
                    binding.fromSp.setSelection(0)

                    binding.progressBarFrom.visibility = View.GONE
                    binding.progressBarTo.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBarFrom.visibility = View.GONE
                binding.progressBarTo.visibility = View.GONE
            }
        })
    }
}
