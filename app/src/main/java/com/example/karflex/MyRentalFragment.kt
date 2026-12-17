package com.example.karflex

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.entities.RentalListItem
import com.example.karflex.data.repository.RentalRepository
import com.example.karflex.databinding.FragmentMyRentalBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
        val dialogView = layoutInflater.inflate(R.layout.update_duration_form, null)

        val etDuration = dialogView.findViewById<EditText>(R.id.etDuration)
        val btnUpdate = dialogView.findViewById<Button>(R.id.btnUpdateDuration)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnUpdate.setOnClickListener {
            val newDuration = etDuration.text.toString().toIntOrNull()
            if (newDuration == null || newDuration <= 0) {
                Toast.makeText(requireContext(), "Duration must be more than 0", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) { rentalRepo.updateRentalDuration(item.RentalId, newDuration) }
                    loadRentals()
                }
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun deleteRental(item: RentalListItem) {
        val dialogView = layoutInflater.inflate(R.layout.delete_form, null)
        val btnYES = dialogView.findViewById<Button>(R.id.btnYES)
        val btnNO = dialogView.findViewById<Button>(R.id.btnNO)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        btnYES.setOnClickListener {
            lifecycleScope.launch {
                withContext(Dispatchers.IO) { rentalRepo.cancelRental(item.RentalId) }
                loadRentals()
            }
            dialog.dismiss()
        }

        btnNO.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
