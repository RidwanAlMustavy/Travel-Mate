package com.example.trip_r.Activity

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.trip_r.R
import com.example.trip_r.databinding.ActivityTicketBuyBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

class TicketBuyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketBuyBinding
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketBuyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTicketDetails()

        binding.backBtn.setOnClickListener { finish() }

        binding.buyBtn.setOnClickListener {
            showPaymentDialog()
        }
    }

    private fun setupTicketDetails() {

        val companyName = intent.getStringExtra("companyName") ?: "Travel Partner"
        val from = intent.getStringExtra("tripFrom") ?: "From"
        val to = intent.getStringExtra("tripTo") ?: "To"
        val time = intent.getStringExtra("time") ?: "N/A"
        val passengerCount = intent.getIntExtra("passenger", 1)
        val totalPrice = intent.getDoubleExtra("totalPrice", 0.0)
        val logoUrl = intent.getStringExtra("logoUrl")

        binding.apply {
            companyTxt.text = companyName
            fromTxt.text = from.uppercase()
            toTxt.text = to.uppercase()
            timeTxt.text = time
            passengerTxt.text = if (passengerCount > 1) "$passengerCount Passengers" else "1 Passenger"
            priceTxt.text = "$${String.format("%.2f", totalPrice)}"

            Glide.with(this@TicketBuyActivity)
                .load(logoUrl)
                .placeholder(R.drawable.airplane)
                .into(logo)
        }
    }

    private fun showPaymentDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_payment)

        dialog.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            it.setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val payBtn = dialog.findViewById<Button>(R.id.confirmPayBtn)
        val cardEt = dialog.findViewById<EditText>(R.id.cardNumberEt)
        val expiryEt = dialog.findViewById<EditText>(R.id.expiryEt)
        val cvvEt = dialog.findViewById<EditText>(R.id.cvvEt)

        payBtn.setOnClickListener {
            val cardNumber = cardEt.text.toString().trim()
            val expiry = expiryEt.text.toString().trim()
            val cvv = cvvEt.text.toString().trim()

            if (cardNumber.length < 16 || expiry.isEmpty() || cvv.length < 3) {
                Toast.makeText(this, "Please check your card details", Toast.LENGTH_SHORT).show()
            } else {
                dialog.dismiss()
                startMockPaymentProcess()
            }
        }
        dialog.show()
    }

    private fun startMockPaymentProcess() {

        binding.buyBtn.visibility = View.INVISIBLE

        Toast.makeText(this, "Validating with Bank...", Toast.LENGTH_SHORT).show()

        Handler(Looper.getMainLooper()).postDelayed({
            saveBookingToFirebase()
        }, 2000)
    }

    private fun saveBookingToFirebase() {
        val uid = auth.currentUser?.uid ?: return


        val bookingRef = database.child("Bookings").child(uid).push()
        val bookingId = bookingRef.key ?: return

        val bookingData = hashMapOf(
            "bookingId" to bookingId,
            "companyName" to (intent.getStringExtra("companyName") ?: "Travel Mate"),
            "from" to (intent.getStringExtra("tripFrom") ?: "Unknown"),
            "to" to (intent.getStringExtra("tripTo") ?: "Unknown"),
            "time" to (intent.getStringExtra("time") ?: "N/A"),
            "totalPrice" to intent.getDoubleExtra("totalPrice", 0.0),
            "passengers" to intent.getIntExtra("passenger", 1),
            "status" to "Confirmed",
            "timestamp" to ServerValue.TIMESTAMP
        )

        bookingRef.setValue(bookingData)
            .addOnSuccessListener {
                Log.d("FirebaseSuccess", "Booking saved: $bookingId")
                navigateToSuccess()
            }
            .addOnFailureListener { e ->

                binding.buyBtn.visibility = View.VISIBLE
                Log.e("FirebaseError", "Write failed: ${e.message}")
                Toast.makeText(this, "Database Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun navigateToSuccess() {
        val intent = Intent(this, SuccessActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}