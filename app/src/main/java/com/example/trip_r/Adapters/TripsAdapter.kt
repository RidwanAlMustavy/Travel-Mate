package com.example.trip_r.Adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.trip_r.Activity.TicketBuyActivity
import com.example.trip_r.Model.Trip
import com.example.trip_r.R

class TripsAdapter(
    private val trips: List<Trip>,
    private val passenger: Int = 1 // default 1
) : RecyclerView.Adapter<TripsAdapter.TripViewHolder>() {

    inner class TripViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val logo: ImageView = view.findViewById(R.id.logo)
        val companyTxt: TextView = view.findViewById(R.id.companyTxt)
        val fromTxt: TextView = view.findViewById(R.id.fromTxt)
        val fromShortTxt: TextView = view.findViewById(R.id.fromShortTxt)
        val toTxt: TextView = view.findViewById(R.id.toTxt)
        val toShortTxt: TextView = view.findViewById(R.id.toShortTxt)
        val arrivalTxt: TextView = view.findViewById(R.id.arrivalTxt)
        val priceTxt: TextView = view.findViewById(R.id.priceTxt)
        val scoreTxt: TextView = view.findViewById(R.id.scoreTxt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_upcoming_trip, parent, false)
        return TripViewHolder(view)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        val trip = trips[position]


        if (!trip.companyLogo.isNullOrEmpty()) {
            Glide.with(holder.logo.context)
                .load(trip.companyLogo)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.logo)
        } else {
            holder.logo.setImageResource(R.drawable.ic_launcher_background)
        }

        holder.companyTxt.text = trip.companyName
        holder.fromTxt.text = trip.from
        holder.fromShortTxt.text = trip.fromShort
        holder.toTxt.text = trip.to
        holder.toShortTxt.text = trip.toShort
        holder.arrivalTxt.text = trip.time
        holder.scoreTxt.text = trip.score.toString()


        val totalPrice = (trip.price * passenger).coerceAtMost(trip.price * 4)
        holder.priceTxt.text = "$%.2f".format(totalPrice)


        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, TicketBuyActivity::class.java).apply {
                putExtra("tripFrom", trip.from)
                putExtra("tripTo", trip.to)
                putExtra("companyName", trip.companyName)
                putExtra("passenger", passenger)
                putExtra("totalPrice", totalPrice)
                putExtra("time", trip.time)
                putExtra("logoUrl", trip.companyLogo) // fixed
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = trips.size
}
