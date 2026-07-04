package com.example.wisata.network

import com.example.wisata.model.Destinasi
import retrofit2.http.GET

interface WisataService {
    @GET("v1/28efb909-26c8-4aa4-b65d-a8a1de0ca865")
    suspend fun getDestinasi(): List<Destinasi>
}
