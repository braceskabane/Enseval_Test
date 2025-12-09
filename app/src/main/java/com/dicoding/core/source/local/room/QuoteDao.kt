package com.dicoding.core.source.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dicoding.core.source.local.entity.QuoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Query("SELECT * FROM favorite_quotes ORDER BY timestamp_saved DESC")
    fun getAllFavorites(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM favorite_quotes WHERE id = :quoteId")
    fun getFavoriteById(quoteId: Int): Flow<QuoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(quote: QuoteEntity)

    @Delete
    suspend fun deleteFavorite(quote: QuoteEntity)

    @Query("DELETE FROM favorite_quotes WHERE id = :quoteId")
    suspend fun deleteFavoriteById(quoteId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_quotes WHERE id = :quoteId)")
    fun isFavorite(quoteId: Int): Flow<Boolean>
}