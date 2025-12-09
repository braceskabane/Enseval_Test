package com.dicoding.core.domain.model

data class FavoriteQuote(
    val id: Int,
    val body: String,
    val author: String,
    val timestampSaved: Long
)