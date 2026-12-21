package com.example.karflex

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.karflex.data.entities.VehicleCard
import com.example.karflex.databinding.ItemVehicleBinding
import com.example.karflex.utils.loadRemoteImage
import java.text.NumberFormat
import java.util.Locale

class VehicleAdapter(private val onClick: (VehicleCard) -> Unit) : RecyclerView.Adapter<VehicleAdapter.Holder>() {
    private var items = emptyList<VehicleCard>()

    fun submitList(value: List<VehicleCard>) {
        items = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemVehicleBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val binding: ItemVehicleBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: VehicleCard) {
            binding.modelName.text = item.modelName
            binding.brand.text = item.brand
            binding.transmission.text = item.transmission
            binding.price.text = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                .format(item.pricePerDay) + "/day"

            val isRented = item.status?.equals("Active", ignoreCase = true) == true

            if (isRented) {
                binding.root.setCardBackgroundColor(ColorStateList.valueOf(Color.parseColor("#E53935")))
                binding.root.strokeColor = Color.parseColor("#B71C1C")
                binding.modelName.setTextColor(Color.WHITE)
                binding.brand.setTextColor(Color.parseColor("#FFCDD2"))
                binding.transmission.setTextColor(Color.parseColor("#FFCDD2"))
                binding.price.setTextColor(Color.WHITE)
                binding.status.text = "Rented Out"
                binding.status.setTextColor(Color.WHITE)
            } else {
                binding.root.setCardBackgroundColor(ColorStateList.valueOf(Color.WHITE))
                binding.root.strokeColor = Color.parseColor("#E0E0E0")
                binding.modelName.setTextColor(Color.BLACK)
                binding.brand.setTextColor(Color.parseColor("#757575"))
                binding.transmission.setTextColor(Color.parseColor("#757575"))
                binding.price.setTextColor(Color.parseColor("#1E88E5"))
                binding.status.text = "Available now"
                binding.status.setTextColor(Color.parseColor("#2E7D32"))
            }

            binding.vehicleImage.loadRemoteImage(item.image)
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
