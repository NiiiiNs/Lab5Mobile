package com.example.lab5.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab5.R
import com.example.lab5.databinding.ItemFlightBinding
import com.example.lab5.domain.model.FlightDisplay

class FlightAdapter(
    private var items: List<FlightDisplay> = emptyList(),
    private val onFavClick: (FlightDisplay) -> Unit
) : RecyclerView.Adapter<FlightAdapter.VH>() {

    class VH(val binding: ItemFlightBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFlightBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        with(holder.binding) {
            departureCode.text = item.departureCode
            departureName.text = item.departureName
            arrivalCode.text = item.arrivalCode
            arrivalName.text = item.arrivalName

            favButton.setImageResource(
                if (item.isFavorite) {
                    R.drawable.ic_favorite_filled
                } else {
                    R.drawable.ic_favorite_border
                }
            )

            favButton.contentDescription = root.context.getString(
                if (item.isFavorite) R.string.remove_favorite
                else R.string.favorite_button
            )

            favButton.setOnClickListener {
                onFavClick(item)
            }
        }
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<FlightDisplay>) {
        items = newItems
        notifyDataSetChanged()
    }
}