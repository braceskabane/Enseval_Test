package com.dicoding.presentation

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.celerates.databinding.ActivityFavoriteBinding
import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.source.Resource
import com.dicoding.presentation.adapter.FavoriteAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
@AndroidEntryPoint
class FavoriteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoriteBinding
    private val viewModel: FavoriteViewModel by viewModels()
    private lateinit var adapter: FavoriteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Favorites"
    }

    private fun setupRecyclerView() {
        adapter = FavoriteAdapter(
            onDeleteClick = { quoteId ->
                showDeleteConfirmation(quoteId)
            }
        )

        binding.rvFavorites.layoutManager = LinearLayoutManager(this)
        binding.rvFavorites.adapter = adapter
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.favoritesState.collect { resource ->
                    handleFavoritesState(resource)
                }
            }
        }
    }

    private fun handleFavoritesState(resource: Resource<List<FavoriteQuote>>) {
        when (resource) {
            is Resource.Loading -> {
                showLoading()
                hideError()
                hideEmpty()
                hideList()
            }

            is Resource.Success -> {
                hideLoading()
                hideError()

                val favorites = resource.data ?: emptyList()
                if (favorites.isEmpty()) {
                    showEmpty()
                    hideList()
                } else {
                    hideEmpty()
                    showList()
                    adapter.submitList(favorites)
                }
            }

            is Resource.Error -> {
                hideLoading()
                hideEmpty()
                hideList()
                showError(resource.message ?: "Failed to load favorites")
            }

            else -> Unit
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.rvFavorites.visibility = View.GONE
        binding.emptyLayout.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.errorLayout.visibility = View.VISIBLE
        binding.tvError.text = message
    }

    private fun hideError() {
        binding.errorLayout.visibility = View.GONE
    }

    private fun showEmpty() {
        binding.emptyLayout.visibility = View.VISIBLE
        binding.rvFavorites.visibility = View.GONE
    }

    private fun hideEmpty() {
        binding.emptyLayout.visibility = View.GONE
    }

    private fun showList() {
        binding.rvFavorites.visibility = View.VISIBLE
    }

    private fun hideList() {
        binding.rvFavorites.visibility = View.GONE
    }

    private fun setupClickListeners() {
        binding.btnRetry.setOnClickListener {
            viewModel.loadFavorites()
        }

        binding.btnDemoNormal.setOnClickListener {
            viewModel.loadFavorites()
        }

        binding.btnDemoLoading.setOnClickListener {
            showLoading()
        }

        binding.btnDemoError.setOnClickListener {
            showError("Failed to load favorites")
        }
    }


    private fun showDeleteConfirmation(quoteId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Favorite")
            .setMessage("Are you sure you want to delete this quote from favorites?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteFavorite(quoteId)
                Toast.makeText(this, "Quote removed from favorites", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .setCancelable(true)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadFavorites()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
