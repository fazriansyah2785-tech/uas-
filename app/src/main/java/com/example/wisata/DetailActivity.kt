package com.example.wisata

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val detailToolbar: com.google.android.material.appbar.MaterialToolbar = findViewById(R.id.detailToolbar)
        setSupportActionBar(detailToolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val imageView: ImageView = findViewById(R.id.imageDetail)
        val textTitle: TextView = findViewById(R.id.textDetailTitle)
        val textCategory: TextView = findViewById(R.id.textDetailCategory)
        val textLocation: TextView = findViewById(R.id.textDetailLocation)
        val textDescription: TextView = findViewById(R.id.textDetailDescription)
        val textFlightPrice: TextView = findViewById(R.id.textFlightPriceDetail)
        val textApiSource: TextView = findViewById(R.id.textDetailApiSource)

        val name = intent.getStringExtra("DESTINASI_NAME") ?: "Destinasi"
        val category = intent.getStringExtra("DESTINASI_CATEGORY") ?: "-"
        val location = intent.getStringExtra("DESTINASI_LOCATION") ?: "-"
        val description = intent.getStringExtra("DESTINASI_DESCRIPTION") ?: "Deskripsi belum tersedia"
        val imageUrl = intent.getStringExtra("DESTINASI_IMAGE_URL")
        val flightPrice = intent.getStringExtra("DESTINASI_FLIGHT_PRICE") ?: "Tidak tersedia"

        supportActionBar?.title = name

        if (!imageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imageView)
        }

        textTitle.text = name
        textCategory.text = category
        textLocation.text = "📍 $location"
        textDescription.text = description
        textFlightPrice.text = "Estimasi Tiket Pesawat: $flightPrice"
        textApiSource.text = "Sumber: Data Wisata Indonesia 2024"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
