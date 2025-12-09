package com.dicoding.core.source.remote

import com.dicoding.core.source.Resource
import com.dicoding.core.source.remote.network.ApiResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

abstract class NetworkOnlyResource<RequestType> {

    fun asFlow(): Flow<Resource<RequestType>> = flow {
        emit(Resource.Loading())

        when (val apiResponse = createCall().first()) {
            is ApiResponse.Success -> {
                emit(Resource.Success(apiResponse.data))
            }
            is ApiResponse.Error -> {
                emit(Resource.Error(apiResponse.errorMessage))
            }
            is ApiResponse.Empty -> {
                emit(Resource.Error("Data tidak ditemukan"))
            }
        }
    }

    protected abstract suspend fun createCall(): Flow<ApiResponse<RequestType>>
}