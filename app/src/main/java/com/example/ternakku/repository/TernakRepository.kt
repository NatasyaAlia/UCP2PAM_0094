package com.example.ternakku.repository

import com.example.ternakku.data.TokenManager
import com.example.ternakku.model.ErrorResponse
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.network.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.username)
                Result.success(body)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(username.trim(), email.trim(), password)
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengambil data ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengambil detail ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambahkan ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data ternak: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data ternak: ${e.localizedMessage}"))
        }
    }

    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val errorResponse = Gson().fromJson(errorJson, ErrorResponse::class.java)
                val validationMsg = errorResponse.errors?.firstOrNull()?.message
                validationMsg ?: errorResponse.message ?: "Error ${response.code()}"
            } else {
                "Error ${response.code()}: ${response.message()}"
            }
        } catch (_: Exception) {
            "Terjadi kesalahan (Kode ${response.code()})"
        }
    }
}