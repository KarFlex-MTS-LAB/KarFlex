package com.example.karflex

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.entities.RentalListItem
import com.example.karflex.data.repository.RentalRepository
import com.example.karflex.databinding.FragmentMyRentalBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyRentalFragment : Fragment() {
    private var _binding: FragmentMyRentalBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RentalAdapter
    private lateinit var rentalRepo: RentalRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyRentalBinding.inflate(inflater, container, false)
        rentalRepo = RentalRepository(requireContext())

        adapter = RentalAdapter(::updateRental, ::deleteRental)
        binding.rentalList.layoutManager = LinearLayoutManager(requireContext())
        binding.rentalList.adapter = adapter

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadRentals()
    }

    private fun loadRentals() {
        lifecycleScope.launch {
            val username = sessionUsername()
            val user = withContext(Dispatchers.IO) { rentalRepo.getUserByUsername(username) }
            if (user != null) {
                val items = withContext(Dispatchers.IO) { rentalRepo.getRentalsForActiveUser(user.UserId) }
                adapter.submitList(items)
            }
        }
    }

    private fun sessionUsername() =
        requireContext().getSharedPreferences("session", 0).getString("username", "") ?: ""

    private fun updateRental(item: RentalListItem) {
        val input = EditText(requireContext()).apply { inputType = InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(requireContext())
            .setTitle("Update duration")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value == null || value <= 0) {
                    Toast.makeText(requireContext(), "Duration must be more than 0", Toast.LENGTH_SHORT).show()
                } else {
                    lifecycleScope.launch {
                        withContext(Dispatchers.IO) { rentalRepo.updateRentalDuration(item.RentalId, value) }
                        loadRentals()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteRental(item: RentalListItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Cancel rental?")
            .setMessage("This action cannot be undone.")
            .setPositiveButton("Cancel rental") { _, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) { rentalRepo.cancelRental(item.RentalId) }
                    loadRentals()
                }
            }
            .setNegativeButton("Keep", null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
