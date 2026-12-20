package com.example.karflex.data.entities

data class VehicleCard(
    val VehicleId: Int,
    val modelName: String,
    val brand: String,
    val transmission: String,
    val pricePerDay: Int,
    val image: String,
    val status: String?
)
