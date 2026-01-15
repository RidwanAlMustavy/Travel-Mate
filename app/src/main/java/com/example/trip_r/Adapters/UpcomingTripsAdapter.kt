package com.example.trip_r.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.trip_r.Model.Trip
import com.example.trip_r.R

class UpcomingTripsAdapter(
    private val trips: List<Trip>
) : RecyclerView.Adapter<UpcomingTripsAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_upcoming_trip, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val trip = trips[position]

        holder.companyTxt.text = trip.companyName
        holder.fromTxt.text = trip.from
        holder.fromShortTxt.text = trip.fromShort
        holder.toTxt.text = trip.to
        holder.toShortTxt.text = trip.toShort
        holder.arrivalTxt.text = trip.arriveTime
        holder.priceTxt.text = "$${trip.price}"
        holder.scoreTxt.text = trip.score.toString()

        if (trip.companyLogo.isNotEmpty()) {
            Glide.with(holder.logo.context)
                .load(trip.companyLogo)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.logo)
        } else {
            holder.logo.setImageResource(R.drawable.ic_launcher_background)
        }
    }

    override fun getItemCount(): Int = trips.size
}
