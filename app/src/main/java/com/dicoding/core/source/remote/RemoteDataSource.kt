package com.dicoding.core.source.remote

import com.dicoding.core.source.remote.network.ApiResponse
import com.dicoding.core.source.remote.network.ApiService
import com.dicoding.core.source.remote.response.QuoteItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteDataSource @Inject constructor(
    private val apiService: ApiService
) {
    fun getQuote(): Flow<ApiResponse<QuoteItem>> {
        return flow {
            val result: ApiResponse<QuoteItem> = try {
                val response = apiService.getQuote()

                if (response.quote != null) {
                    ApiResponse.Success(response.quote)
                } else {
                    ApiResponse.Empty
                }
            } catch (e: retrofit2.HttpException) {
                val errorMessage = when (e.code()) {
                    400 -> "Request tidak valid"
                    401 -> "Sesi habis. Login kembali"
                    403 -> "Tidak memiliki akses"
                    404 -> "Data tidak ditemukan"
                    500 -> "Server error"
                    503 -> "Server maintenance"
                    else -> "Error ${e.code()}"
                }
                ApiResponse.Error(errorMessage)
            } catch (_: java.net.UnknownHostException) {
                ApiResponse.Error("Tidak ada koneksi internet")
            } catch (_: java.net.SocketTimeoutException) {
                ApiResponse.Error("Koneksi timeout")
            } catch (_: java.net.ConnectException) {
                ApiResponse.Error("Tidak dapat terhubung ke server")
            } catch (_: javax.net.ssl.SSLException) {
                ApiResponse.Error("Koneksi tidak aman")
            } catch (e: java.io.IOException) {
                ApiResponse.Error("Kesalahan jaringan: ${e.localizedMessage}")
            } catch (_: com.google.gson.JsonSyntaxException) {
                ApiResponse.Error("Format data tidak valid")
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error in getAllPosts")
                ApiResponse.Error("Terjadi kesalahan: ${e.message}")
            }

            emit(result)
        }.flowOn(Dispatchers.IO) // ✅ Sekarang aman karena emit() di luar catch
    }
}