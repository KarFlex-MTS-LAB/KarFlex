package com.example.karflex.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.karflex.data.entities.Vehicle
import com.example.karflex.data.entities.VehicleCard
import com.example.karflex.data.entities.VehicleDetail

@Dao
interface VehicleDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAVehicle(vehicle: Vehicle)

    @Query("""
        SELECT v.VehicleId, v.modelName, v.brand, v.transmission, v.pricePerDay, v.image, MAX(r.status) as status
        FROM vehicle v
        LEFT JOIN rentals r ON v.VehicleId = r.VehicleId AND r.status = 'Active'
        GROUP BY v.VehicleId
    """)
    suspend fun getVehiclecard(): List<VehicleCard>

    @Query("""
        SELECT v.VehicleId, v.modelName, v.type, v.brand, v.pricePerDay, v.transmission, v.image, v.description, MAX(r.status) as status
        FROM vehicle v
        LEFT JOIN rentals r ON v.VehicleId = r.VehicleId AND r.status = 'Active'
        WHERE v.VehicleId = :vehicleId
        GROUP BY v.VehicleId
    """)
    suspend fun getVehicleById(vehicleId: Int): VehicleDetail?
}
