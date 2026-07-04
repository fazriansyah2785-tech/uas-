package com.example.wisata.model

data class Destinasi(
    val id: Int,
    val name: String,
    val category: String,
    val location: String,
    val description: String,
    val imageUrl: String,
    val flightPrice: String = "N/A"
)
