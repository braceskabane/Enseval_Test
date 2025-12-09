package com.dicoding.core.source.local

import com.dicoding.core.source.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

abstract class LocalOnlyResource<ResultType> {

    fun asFlow(): Flow<Resource<ResultType>> = flow {
        emit(Resource.Loading())

        loadFromDB()
            .catch { e ->
                emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan"))
            }
            .collect { data ->
                emit(Resource.Success(data))
            }
    }

    protected abstract fun loadFromDB(): Flow<ResultType>
}