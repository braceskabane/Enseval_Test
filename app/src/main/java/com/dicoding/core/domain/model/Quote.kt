package com.dicoding.core.domain.model

data class Quote(
    val id: Int,
    val body: String,
    val author: String,
    val tags: List<String> = emptyList()
)