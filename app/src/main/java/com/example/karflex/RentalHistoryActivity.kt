package com.example.karflex

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.karflex.data.entities.RentalListItem
import com.example.karflex.data.repository.RentalRepository
import com.example.karflex.databinding.ActivityRentalHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RentalHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRentalHistoryBinding
    private lateinit var rentalRepo: RentalRepository
    private var allItems = emptyList<RentalListItem>()
    private val adapter = RentalAdapter(null, null) // Null callbacks -> no Update & Cancel buttons

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRentalHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rentalRepo = RentalRepository(this)

        binding.btnReturn.setOnClickListener {
            finish()
        }

        binding.historyList.layoutManager = LinearLayoutManager(this)
        binding.historyList.adapter = adapter

        binding.search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString().orEmpty()
                adapter.submitList(allItems.filter { it.modelName.contains(query, ignoreCase = true) })
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        })

        lifecycleScope.launch {
            val username = getSharedPreferences("session", 0).getString("username", "") ?: ""
            val user = withContext(Dispatchers.IO) { rentalRepo.getUserByUsername(username) } ?: return@launch
            allItems = withContext(Dispatchers.IO) { rentalRepo.getRentalsForUser(user.UserId) }
            adapter.submitList(allItems)
        }
    }
}
