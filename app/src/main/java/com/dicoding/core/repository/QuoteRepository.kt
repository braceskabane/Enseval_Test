package com.dicoding.core.repository

import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.domain.repository.IQuoteRepository
import com.dicoding.core.source.Resource
import com.dicoding.core.source.local.LocalDataSource
import com.dicoding.core.source.local.LocalOnlyResource
import com.dicoding.core.source.local.entity.QuoteEntity
import com.dicoding.core.source.remote.NetworkOnlyResource
import com.dicoding.core.source.remote.RemoteDataSource
import com.dicoding.core.source.remote.network.ApiResponse
import com.dicoding.core.source.remote.response.QuoteItem
import com.dicoding.core.utils.mapper.QuoteMapper.toDomain
import com.dicoding.core.utils.mapper.QuoteMapper.toDomainList
import com.dicoding.core.utils.mapper.QuoteMapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuoteRepository @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : IQuoteRepository {

    override fun getQuoteOfTheDay(): Flow<Resource<Quote>> {
        return object : NetworkOnlyResource<QuoteItem>() {
            override suspend fun createCall(): Flow<ApiResponse<QuoteItem>> {
                return remoteDataSource.getQuote()
            }
        }.asFlow().map { resource ->
            when (resource) {
                is Resource.Success -> {
                    val quote = resource.data?.toDomain()
                    if (quote != null) {
                        Resource.Success(quote)
                    } else {
                        Resource.Error("Quote tidak valid")
                    }
                }
                is Resource.Loading -> Resource.Loading()
                is Resource.Error -> Resource.Error(resource.message ?: "Terjadi kesalahan")
                is Resource.Message -> Resource.Message(resource.message ?: "")
            }
        }
    }

    override fun getAllFavorites(): Flow<Resource<List<FavoriteQuote>>> {
        return object : LocalOnlyResource<List<QuoteEntity>>() {
            override fun loadFromDB(): Flow<List<QuoteEntity>> {
                return localDataSource.getAllFavorites()
            }
        }.asFlow().map { resource ->
            when (resource) {
                is Resource.Success -> {
                    val favorites = resource.data?.toDomainList() ?: emptyList()
                    Resource.Success(favorites)
                }
                is Resource.Loading -> Resource.Loading()
                is Resource.Error -> Resource.Error(resource.message ?: "Terjadi kesalahan")
                is Resource.Message -> Resource.Message(resource.message ?: "")
            }
        }
    }

    override fun isFavorite(quoteId: Int): Flow<Boolean> =
        localDataSource.isFavorite(quoteId)

    override suspend fun addToFavorite(quote: Quote) {
        val entity = quote.toEntity()
        localDataSource.insertFavorite(entity)
    }

    override suspend fun removeFromFavorite(quoteId: Int) =
        localDataSource.deleteFavoriteById(quoteId)

}