package com.ghifarie.cookingmama

import android.location.Address
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MarketAdapter(
    private var list: List<Address>,
    private val onRuteClick: (Address) -> Unit
) : RecyclerView.Adapter<MarketAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvItemName)
        val address: TextView = v.findViewById(R.id.tvItemAddress)
        val btnRute: Button = v.findViewById(R.id.btnRute)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_market, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        // Menampilkan nama lokasi atau baris pertama alamat
        holder.name.text = item.featureName ?: "Lokasi"
        holder.address.text = item.getAddressLine(0)
        holder.btnRute.setOnClickListener { onRuteClick(item) }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Address>) {
        list = newList
        notifyDataSetChanged()
    }
}