package com.dicoding.presentation

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dicoding.celerates.R
import com.dicoding.celerates.databinding.ActivityMainBinding
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.source.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private var currentQuote: Quote? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupClickListeners()
        setupDemoControls()
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.quoteState.collect { resource ->
                    handleQuoteState(resource)
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isFavorite.collect { isFavorite ->
                    updateFavoriteButton(isFavorite)
                }
            }
        }
    }

    private fun handleQuoteState(resource: Resource<Quote>) {
        when (resource) {
            is Resource.Loading -> {
                showLoading()
                hideError()
                updateQuoteText("\"Loading...\"", "— Unknown")
            }

            is Resource.Success -> {
                hideLoading()
                hideError()
                resource.data?.let { quote ->
                    currentQuote = quote
                    updateQuoteText("\"${quote.body}\"", "- ${quote.author}")
                }
            }

            is Resource.Error -> {
                hideLoading()
                showError(resource.message ?: "Failed to load quote. Please try again.")
                updateQuoteText("\"Error loading quote\"", "— Try again")
            }

            else -> Unit
        }
    }

    private fun showLoading() {
        binding.loadingOverlay.visibility = View.VISIBLE
        binding.progressBar.visibility = View.VISIBLE
        binding.btnFavorite.isEnabled = false
        binding.btnViewFavorites.isEnabled = false
        binding.btnDemoNormal.isEnabled = false
        binding.btnDemoLoading.isEnabled = false
        binding.btnDemoError.isEnabled = false
        binding.root.isEnabled = false
    }

    private fun hideLoading() {
        binding.loadingOverlay.visibility = View.GONE
        binding.progressBar.visibility = View.GONE
        binding.btnFavorite.isEnabled = true
        binding.btnViewFavorites.isEnabled = true
        binding.btnDemoNormal.isEnabled = true
        binding.btnDemoLoading.isEnabled = true
        binding.btnDemoError.isEnabled = true
        binding.root.isEnabled = true
    }

    private fun showError(message: String) {
        binding.errorBanner.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }

    private fun hideError() {
        binding.errorBanner.visibility = View.GONE
    }

    private fun updateQuoteText(quote: String, author: String) {
        binding.tvQuote.text = quote
        binding.tvAuthor.text = author
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        val button = binding.btnFavorite

        button.iconTint = ColorStateList.valueOf(
            ContextCompat.getColor(this, R.color.purple_primary)
        )

        if (isFavorite) {
            button.text = "Favorited"
            button.icon = ContextCompat.getDrawable(this, R.drawable.ic_favorite_filled)
        } else {
            button.text = "Favorite"
            button.icon = ContextCompat.getDrawable(this, R.drawable.ic_favorite_border)
        }
    }


    private fun setupClickListeners() {
        binding.btnRefresh.setOnClickListener {
            viewModel.refreshQuote()
        }

        binding.btnFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }

        binding.btnViewFavorites.setOnClickListener {
            navigateToFavorites()
        }

        binding.btnDismiss.setOnClickListener {
            hideError()
            viewModel.refreshQuote()
        }
    }

    private fun setupDemoControls() {
        binding.btnDemoNormal.setOnClickListener {
            hideLoading()
            hideError()
            binding.tvQuote.text = "\"The only way to do great work is to love what you do.\""
            binding.tvAuthor.text = "- Steve Jobs"
            currentQuote =
                Quote(1, "The only way to do great work is to love what you do.", "Steve Jobs")
        }

        binding.btnDemoLoading.setOnClickListener {
            showLoading()
            // Tambahkan click listener pada loading overlay
            binding.loadingOverlay.setOnClickListener {
                hideLoading()
                binding.loadingOverlay.setOnClickListener(null)
            }
        }

        binding.btnDemoError.setOnClickListener {
            showError("Failed to load quote. Please try again.")
        }
    }

    private fun navigateToFavorites() {
        startActivity(Intent(this, FavoriteActivity::class.java))
    }

    override fun onResume() {
        super.onResume()
        currentQuote?.let {
            viewModel.checkFavoriteStatus(it.id)
        }
    }
}

