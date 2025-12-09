package com.dicoding.core.domain.repository

import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.source.Resource
import kotlinx.coroutines.flow.Flow

interface IQuoteRepository {
    fun getQuoteOfTheDay(): Flow<Resource<Quote>>
    fun getAllFavorites(): Flow<Resource<List<FavoriteQuote>>>
    fun isFavorite(quoteId: Int): Flow<Boolean>
    suspend fun addToFavorite(quote: Quote)
    suspend fun removeFromFavorite(quoteId: Int)
}