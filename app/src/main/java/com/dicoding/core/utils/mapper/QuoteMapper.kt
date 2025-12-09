package com.dicoding.core.utils.mapper

import com.dicoding.core.domain.model.FavoriteQuote
import com.dicoding.core.domain.model.Quote
import com.dicoding.core.source.local.entity.QuoteEntity
import com.dicoding.core.source.remote.response.QuoteItem

object QuoteMapper {

    fun QuoteItem.toDomain(): Quote {
        return Quote(
            id = this.id ?: 0,
            body = this.body ?: "",
            author = this.author ?: "Unknown",
            tags = this.tags?.filterNotNull() ?: emptyList()
        )
    }

    fun Quote.toEntity(timestampSaved: Long = System.currentTimeMillis()): QuoteEntity {
        return QuoteEntity(
            id = this.id,
            body = this.body,
            author = this.author,
            timestampSaved = timestampSaved
        )
    }

    fun QuoteEntity.toDomain(): FavoriteQuote {
        return FavoriteQuote(
            id = this.id,
            body = this.body,
            author = this.author,
            timestampSaved = this.timestampSaved
        )
    }

    fun List<QuoteEntity>.toDomainList(): List<FavoriteQuote> {
        return this.map { it.toDomain() }
    }
}