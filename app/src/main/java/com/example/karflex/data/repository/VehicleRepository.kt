package com.example.karflex.data.repository

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.example.karflex.AppDatabase
import com.example.karflex.data.client.VolleyClient
import com.example.karflex.data.entities.Vehicle
import com.example.karflex.data.entities.VehicleCard
import com.example.karflex.data.entities.VehicleDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import kotlin.coroutines.resume

data class ItemDTO(
    val id: Int,
    val modelName: String,
    val type: String,
    val brand: String,
    val pricePerDay: Int,
    val transmission: String,
    val image: String,
    val description: String
)

class VehicleRepository(private val context: Context) {

    suspend fun initialVehicle() = suspendCancellableCoroutine<Unit> { continuation ->
        val request = JsonArrayRequest(
            Request.Method.GET,
            VolleyClient.BASE_URL,
            null,
            { response: JSONArray ->
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        for (index in 0 until response.length()) {
                            val item = response.getJSONObject(index)
                            AppDatabase.getDatabase(context).VehicleDao().insertAVehicle(
                                Vehicle(
                                    VehicleId = item.getInt("id"),
                                    modelName = item.getString("model_name"),
                                    type = item.getString("type"),
                                    brand = item.getString("brand"),
                                    pricePerDay = item.getInt("price_per_day"),
                                    transmission = item.getString("transmission"),
                                    image = item.getString("image_url"),
                                    description = item.getString("description")
                                )
                            )
                        }
                    }
                    if (continuation.isActive) continuation.resume(Unit)
                }
            },
            { if (continuation.isActive) continuation.resume(Unit) }
        )
        VolleyClient.getInstance(context).addToRequestQueue(request)
        continuation.invokeOnCancellation { request.cancel() }
    }

    suspend fun getVehicle(): List<VehicleCard> {
        return try {
            val response = AppDatabase.getDatabase(context).VehicleDao().getVehiclecard()
            println("Successfully get all data from database")
            response
        } catch (e: Exception) {
            println("ERROR DURING GET VEHICLE FROM DATABASE: ${e.message}")
            emptyList()
        }
    }

    suspend fun getVehicleDetail(VehicleId: Int): VehicleDetail? {
        return try {
            val response = AppDatabase.getDatabase(context).VehicleDao().getVehicleById(VehicleId)
            println("Successfully get detail vehicle")
            response
        } catch (e: Exception) {
            println("ERROR DURING GET VEHICLE DETAIL: ${e.message}")
            null
        }
    }
}
