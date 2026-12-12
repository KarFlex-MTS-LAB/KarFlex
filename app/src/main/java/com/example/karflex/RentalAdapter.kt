package com.example.karflex

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.karflex.data.entities.RentalListItem
import com.example.karflex.databinding.ItemRentalBinding
import com.example.karflex.utils.loadRemoteImage

class RentalAdapter(
    private val onUpdate: ((RentalListItem) -> Unit)? = null,
    private val onDelete: ((RentalListItem) -> Unit)? = null
) : RecyclerView.Adapter<RentalAdapter.Holder>() {

    private var items = emptyList<RentalListItem>()

    fun submitList(value: List<RentalListItem>) {
        items = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemRentalBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val binding: ItemRentalBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RentalListItem) {
            binding.modelName.text = "${item.modelName} (${item.brand})"
            binding.details.text = "Start: ${item.startDate}  •  ${item.duration} day(s)"
            binding.status.text = item.status

            if (item.status == "Active") {
                binding.status.setTextColor(Color.parseColor("#2E7D32")) // Green
            } else {
                binding.status.setTextColor(Color.parseColor("#757575")) // Gray
            }

            binding.vehicleImage.loadRemoteImage(item.image)

            // Sembunyikan tombol Update & Cancel jika listener null (seperti di Rental History)
            if (onUpdate != null && onDelete != null) {
                binding.layoutActions.visibility = View.VISIBLE
                binding.update.setOnClickListener { onUpdate.invoke(item) }
                binding.delete.setOnClickListener { onDelete.invoke(item) }
            } else {
                binding.layoutActions.visibility = View.GONE
            }
        }
    }
}
