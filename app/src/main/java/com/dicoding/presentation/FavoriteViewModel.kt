package com.dicoding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicoding.core.domain.interactor.QuoteInteractor
import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.source.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val quoteInteractor: QuoteInteractor
) : ViewModel() {

    private val _favoritesState = MutableStateFlow<Resource<List<FavoriteQuote>>>(Resource.Loading())
    val favoritesState: StateFlow<Resource<List<FavoriteQuote>>> = _favoritesState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _favoritesState.value = Resource.Loading()

            quoteInteractor.getAllFavorites()
                .catch { e ->
                    _favoritesState.value = Resource.Error(
                        e.message ?: "Failed to load favorites"
                    )
                }
                .collect { resource ->
                    _favoritesState.value = resource
                }
        }
    }

    fun deleteFavorite(quoteId: Int) {
        viewModelScope.launch {
            try {
                quoteInteractor.removeFromFavorite(quoteId)
                loadFavorites()
            } catch (_: Exception) {
                _favoritesState.value = Resource.Error("Failed to delete favorite")
            }
        }
    }
}