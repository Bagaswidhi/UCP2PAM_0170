package com.gas.pam_ucp2.repositori

import kotlin.jvm.java
import android.app.Application
import android.content.Context
import com.gas.pam_ucp2.apiservice.ServiceApiTernak
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryDataHewan: RepositoryDataHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {

    // 10.0.2.2 adalah alias localhost laptop jika dijalankan di Android Emulator
    private val baseurl = "http://10.0.2.2:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val authInterceptor = Interceptor { chain ->
        val token = tokenManager.getTokenSync()
        val requestBuilder = chain.request().newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(GsonConverterFactory.create())
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, tokenManager)
    }

    override val repositoryDataHewan: RepositoryDataHewan by lazy {
        JaringanRepositoryDataHewan(retrofitService)
    }
}

class AplikasiDataTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}