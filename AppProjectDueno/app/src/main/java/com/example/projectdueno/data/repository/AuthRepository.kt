package com.example.projectdueno.data.repository

import com.example.projectdueno.data.api.RetrofitClient
import com.example.projectdueno.data.model.*
import com.example.projectdueno.data.preferences.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AuthRepository {

    suspend fun login(email: String, password: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                PreferencesManager.setAuthToken(loginResponse.accessToken)
                Result.success(loginResponse)
            } else {
                Result.failure(Exception("Error en el login: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.register(RegisterRequest(name, email, password))
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                // Guardar el token automáticamente después del registro
                PreferencesManager.setAuthToken(loginResponse.accessToken)
                Result.success(loginResponse)
            } else {
                Result.failure(Exception("Error en el registro: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        PreferencesManager.clearAuthToken()
    }

    suspend fun getCurrentUser(): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getCurrentUser()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo usuario: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadOwnerPhoto(photo: okhttp3.MultipartBody.Part): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.uploadOwnerPhoto(photo)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error subiendo foto: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
