package com.example.wisata.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.wisata.R
import com.example.wisata.model.Destinasi

class WisataAdapter(
    private val items: List<Destinasi>,
    private val onItemClick: (Destinasi) -> Unit
) : RecyclerView.Adapter<WisataAdapter.WisataViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WisataViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_wisata, parent, false)
        return WisataViewHolder(view)
    }

    override fun onBindViewHolder(holder: WisataViewHolder, position: Int) {
        val destinasi = items[position]
        holder.bind(destinasi)
        holder.itemView.setOnClickListener { onItemClick(destinasi) }
    }

    override fun getItemCount(): Int = items.size

    class WisataViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.imageWisata)
        private val title: TextView = itemView.findViewById(R.id.textTitle)
        private val category: TextView = itemView.findViewById(R.id.textCategory)
        private val location: TextView = itemView.findViewById(R.id.textLocation)
        private val flightPrice: TextView = itemView.findViewById(R.id.textFlightPrice)

        fun bind(destinasi: Destinasi) {
            title.text = destinasi.name
            category.text = destinasi.category
            location.text = destinasi.location
            flightPrice.text = "Tiket Medan: ${destinasi.flightPrice}"

            Glide.with(itemView.context)
                .load(destinasi.imageUrl)
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(image)
        }
    }
}
