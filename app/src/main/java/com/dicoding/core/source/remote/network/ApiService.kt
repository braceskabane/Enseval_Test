package com.dicoding.core.source.remote.network

import com.dicoding.core.source.remote.response.GetQuoteResponse
import retrofit2.http.GET

interface ApiService {
    @GET("qotd")
    suspend fun getQuote(): GetQuoteResponse
}