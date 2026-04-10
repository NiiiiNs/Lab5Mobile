package com.example.lab5.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.data.local.entity.Airport
import com.example.lab5.databinding.ItemAirportBinding

class AirportAdapter(
    private var items: List<Airport> = emptyList(),
    private val onClick: (Airport) -> Unit
) : RecyclerView.Adapter<AirportAdapter.VH>() {

    class VH(val binding: ItemAirportBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAirportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        with(holder.binding) {
            airportName.text = item.name
            airportCode.text = item.iataCode

            root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<Airport>) {
        items = newItems
        notifyDataSetChanged()
    }
}