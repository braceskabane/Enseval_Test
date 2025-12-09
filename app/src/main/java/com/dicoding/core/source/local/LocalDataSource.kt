package com.dicoding.core.source.local

import com.dicoding.core.source.local.entity.QuoteEntity
import com.dicoding.core.source.local.room.QuoteDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataSource @Inject constructor(
    private val quoteDao: QuoteDao
) {

    fun getAllFavorites(): Flow<List<QuoteEntity>> = quoteDao.getAllFavorites()

    fun getFavoriteById(quoteId: Int): Flow<QuoteEntity?> = quoteDao.getFavoriteById(quoteId)

    suspend fun insertFavorite(quote: QuoteEntity) = quoteDao.insertFavorite(quote)

    suspend fun deleteFavorite(quote: QuoteEntity) = quoteDao.deleteFavorite(quote)

    suspend fun deleteFavoriteById(quoteId: Int) = quoteDao.deleteFavoriteById(quoteId)

    fun isFavorite(quoteId: Int): Flow<Boolean> = quoteDao.isFavorite(quoteId)
}