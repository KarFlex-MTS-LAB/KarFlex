package com.example.karflex

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.karflex.data.repository.RentalRepository
import com.example.karflex.data.repository.VehicleRepository
import com.example.karflex.databinding.ActivityVehicleDetailBinding
import com.example.karflex.utils.loadRemoteImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VehicleDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var vehicleRepo: VehicleRepository
    private lateinit var rentalRepo: RentalRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vehicleRepo = VehicleRepository(this)
        rentalRepo = RentalRepository(this)

        val id = intent.getIntExtra("VEHICLE_ID", 0)

        lifecycleScope.launch {
            val detail = withContext(Dispatchers.IO) {
                vehicleRepo.getVehicleDetail(id)
            } ?: return@launch

            binding.modelName.text = detail.modelName
            binding.description.text = detail.description
            binding.specs.text = "${detail.brand} • ${detail.type} • ${detail.transmission}\nIDR ${detail.pricePerDay}/day"
            binding.vehicleImage.loadRemoteImage(detail.image)

            if (detail.status == "Active") {
                binding.duration.visibility = View.GONE
                binding.rent.visibility = View.GONE
                binding.rentedNotice.visibility = View.VISIBLE
            }

            binding.rent.setOnClickListener {
                val duration = binding.duration.text.toString().toIntOrNull()
                if (duration == null || duration <= 0) {
                    Toast.makeText(this@VehicleDetailActivity, "Duration must be more than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                lifecycleScope.launch {
                    val username = getSharedPreferences("session", 0).getString("username", "") ?: ""
                    val user = withContext(Dispatchers.IO) { rentalRepo.getUserByUsername(username) }
                    if (user != null) {
                        withContext(Dispatchers.IO) {
                            rentalRepo.addRental(user.UserId, id, duration)
                        }
                        Toast.makeText(this@VehicleDetailActivity, "Rental saved successfully", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
        }
    }
}
