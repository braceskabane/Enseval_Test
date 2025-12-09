package com.dicoding.core.domain.interactor

import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.domain.repository.IQuoteRepository
import com.dicoding.core.domain.usecase.QuoteUseCase
import com.dicoding.core.source.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class QuoteInteractor @Inject constructor(
    private val repository: IQuoteRepository
) : QuoteUseCase {

    override fun getQuoteOfTheDay(): Flow<Resource<Quote>> =
        repository.getQuoteOfTheDay()

    override fun getAllFavorites(): Flow<Resource<List<FavoriteQuote>>> =
        repository.getAllFavorites()

    override fun isFavorite(quoteId: Int): Flow<Boolean> =
        repository.isFavorite(quoteId)

    override suspend fun addToFavorite(quote: Quote) =
        repository.addToFavorite(quote)

    override suspend fun removeFromFavorite(quoteId: Int) =
        repository.removeFromFavorite(quoteId)
}