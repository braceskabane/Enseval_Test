package com.dicoding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dicoding.core.domain.interactor.QuoteInteractor
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.source.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val quoteInteractor: QuoteInteractor
) : ViewModel() {

    private val _quoteState = MutableStateFlow<Resource<Quote>>(Resource.Loading())
    val quoteState: StateFlow<Resource<Quote>> = _quoteState.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _currentQuote = MutableStateFlow<Quote?>(null)

    init {
        loadQuote()
    }

    fun loadQuote() {
        viewModelScope.launch {
            quoteInteractor.getQuoteOfTheDay()
                .collect { resource ->
                    _quoteState.value = resource

                    if (resource is Resource.Success && resource.data != null) {
                        _currentQuote.value = resource.data
                        checkFavoriteStatus(resource.data.id)
                    }
                }
        }
    }

    fun checkFavoriteStatus(quoteId: Int) {
        viewModelScope.launch {
            quoteInteractor.isFavorite(quoteId)
                .collect { isFav ->
                    _isFavorite.value = isFav
                }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val quote = _currentQuote.value ?: return@launch

            if (_isFavorite.value) {
                quoteInteractor.removeFromFavorite(quote.id)
            } else {
                quoteInteractor.addToFavorite(quote)
            }
        }
    }

    fun refreshQuote() {
        loadQuote()
    }
}