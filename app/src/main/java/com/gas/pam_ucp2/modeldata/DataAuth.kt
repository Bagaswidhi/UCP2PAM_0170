package com.gas.pam_ucp2.modeldata

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class DataUser(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: DataUser
)

data class RegisterResponse(
    val message: String,
    val data: DataUser? = null
)