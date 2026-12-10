package com.gas.pam_ucp2.repositori

import com.gas.pam_ucp2.apiservice.ServiceApiTernak
import com.gas.pam_ucp2.modeldata.DataHewan
import com.gas.pam_ucp2.modeldata.RequestHewan
import org.json.JSONObject

interface RepositoryDataHewan {
    suspend fun getSemuaHewan(search: String? = null): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun tambahHewan(request: RequestHewan)
    suspend fun updateHewan(id: Int, request: RequestHewan)
    suspend fun hapusHewan(id: Int)
}

class JaringanRepositoryDataHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryDataHewan {

    override suspend fun getSemuaHewan(search: String?): List<DataHewan> {
        val response = serviceApiTernak.getAllHewan(search?.takeIf { it.isNotBlank() })
        if (response.isSuccessful) {
            return response.body()?.data ?: emptyList()
        } else {
            throw Exception(parseError(response.errorBody()?.string(), "Gagal memuat data (${response.code()})"))
        }
    }

    override suspend fun getSatuHewan(id: Int): DataHewan {
        val response = serviceApiTernak.getHewanById(id)
        if (response.isSuccessful && response.body()?.data != null) {
            return response.body()!!.data!!
        } else {
            throw Exception(parseError(response.errorBody()?.string(), "Detail hewan tidak ditemukan (${response.code()})"))
        }
    }

    override suspend fun tambahHewan(request: RequestHewan) {
        val response = serviceApiTernak.createHewan(request)
        if (!response.isSuccessful) {
            throw Exception(parseError(response.errorBody()?.string(), "Gagal menambah data (${response.code()})"))
        }
    }

    override suspend fun updateHewan(id: Int, request: RequestHewan) {
        val response = serviceApiTernak.updateHewan(id, request)
        if (!response.isSuccessful) {
            throw Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui data (${response.code()})"))
        }
    }

    override suspend fun hapusHewan(id: Int) {
        val response = serviceApiTernak.deleteHewan(id)
        if (!response.isSuccessful) {
            throw Exception(parseError(response.errorBody()?.string(), "Gagal menghapus data (${response.code()})"))
        }
    }

    private fun parseError(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            json.optString("message", fallback).ifBlank { fallback }
        } catch (e: Exception) {
            fallback
        }
    }
}