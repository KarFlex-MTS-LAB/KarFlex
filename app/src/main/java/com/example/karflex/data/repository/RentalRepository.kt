package com.example.karflex.data.repository

import android.content.Context
import com.example.karflex.AppDatabase
import com.example.karflex.data.entities.Rental
import com.example.karflex.data.entities.RentalListItem
import java.time.LocalDate

class RentalRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val rentalDao = db.RentalDao()
    private val userDao = db.UserDao()

    suspend fun getUserByUsername(username: String) = userDao.getUserByUsername(username)

    suspend fun getRentalsForUser(userId: Int): List<RentalListItem> {
        checkAndUpdateExpiredRentals(userId)
        return rentalDao.getRentalsForUser(userId)
    }

    suspend fun getRentalsForActiveUser(userId: Int): List<RentalListItem> {
        checkAndUpdateExpiredRentals(userId)
        return rentalDao.getRentalsForActiveUser(userId)
    }

    suspend fun addRental(userId: Int, vehicleId: Int, duration: Int): Boolean {
        val newRental = Rental(
            UserId = userId,
            VehicleId = vehicleId,
            duration = duration,
            startDate = LocalDate.now().toString(),
            status = "Active"
        )
        rentalDao.insertARental(newRental)
        return true
    }

    suspend fun updateRentalDuration(rentalId: Int, duration: Int) {
        rentalDao.updateDuration(rentalId, duration)
    }

    suspend fun cancelRental(rentalId: Int) {
        rentalDao.deleteRental(rentalId)
    }

    private suspend fun checkAndUpdateExpiredRentals(userId: Int) {
        val rentals = rentalDao.getRentalsForUser(userId)
        val today = LocalDate.now()

        for (item in rentals) {
            if (item.status == "Active") {
                val startDate = runCatching { LocalDate.parse(item.startDate) }.getOrNull()
                if (startDate != null) {
                    val endDate = startDate.plusDays(item.duration.toLong())
                    if (today.isAfter(endDate)) {
                        rentalDao.updateStatus(item.RentalId, "Completed")
                    }
                }
            }
        }
    }
}
