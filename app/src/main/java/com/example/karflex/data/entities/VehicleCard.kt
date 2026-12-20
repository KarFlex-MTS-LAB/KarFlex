package com.example.karflex.data.entities

import android.R
data class VehicleCard(
    val VehicleId: Int,
    val modelName: String,
    val brand: String,
    val pricePerDay: Int,
    val image: String,
    val status: String?
)
