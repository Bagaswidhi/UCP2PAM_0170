package com.gas.pam_ucp2.apiservice

import com.gas.pam_ucp2.modeldata.LoginRequest
import com.gas.pam_ucp2.modeldata.LoginResponse
import com.gas.pam_ucp2.modeldata.RegisterRequest
import com.gas.pam_ucp2.modeldata.RegisterResponse
import com.gas.pam_ucp2.modeldata.RequestHewan
import com.gas.pam_ucp2.modeldata.ResponseHewan
import com.gas.pam_ucp2.modeldata.DataHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiTernak {

    // --- Authentication ---
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // --- CRUDS Katalog Hewan ---
    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null
    ): Response<ResponseHewan<List<DataHewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<ResponseHewan<DataHewan>>

    @POST("hewan")
    suspend fun createHewan(
        @Body request: RequestHewan
    ): Response<ResponseHewan<DataHewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: RequestHewan
    ): Response<ResponseHewan<DataHewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<ResponseHewan<Any>>
}