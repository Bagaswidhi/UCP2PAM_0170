package com.gas.pam_ucp2.repositori


import com.gas.pam_ucp2.apiservice.ServiceApiTernak
import com.gas.pam_ucp2.modeldata.LoginRequest
import com.gas.pam_ucp2.modeldata.LoginResponse
import com.gas.pam_ucp2.modeldata.RegisterRequest
import com.gas.pam_ucp2.modeldata.RegisterResponse
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

interface RepositoryAuth {
    val tokenFlow: Flow<String?>
    suspend fun login(request: LoginRequest): Result<LoginResponse>
    suspend fun register(request: RegisterRequest): Result<RegisterResponse>
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val tokenFlow: Flow<String?> = tokenManager.tokenFlow

    override suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = serviceApiTernak.login(request)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveToken(body.token)
                Result.success(body)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Login gagal (${response.code()})")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return try {
            val response = serviceApiTernak.register(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal (${response.code()})")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            json.optString("message", fallback).ifBlank { fallback }
        } catch (e: Exception) {
            fallback
        }
    }
}