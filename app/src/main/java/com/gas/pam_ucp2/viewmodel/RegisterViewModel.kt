package com.gas.pam_ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.pam_ucp2.modeldata.RegisterRequest
import com.gas.pam_ucp2.repositori.RepositoryAuth
import kotlinx.coroutines.launch

data class UIStateRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    fun updateUsername(username: String) {
        uiStateRegister = uiStateRegister.copy(username = username, errorMessage = null)
    }

    fun updateEmail(email: String) {
        uiStateRegister = uiStateRegister.copy(email = email, errorMessage = null)
    }

    fun updatePassword(password: String) {
        uiStateRegister = uiStateRegister.copy(password = password, errorMessage = null)
    }

    fun register() {
        val username = uiStateRegister.username.trim()
        val email = uiStateRegister.email.trim()
        val password = uiStateRegister.password

        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            uiStateRegister = uiStateRegister.copy(errorMessage = "Semua kolom wajib diisi")
            return
        }

        viewModelScope.launch {
            uiStateRegister = uiStateRegister.copy(isLoading = true, errorMessage = null)
            val result = repositoryAuth.register(
                RegisterRequest(username = username, email = email, password = password)
            )
            result.fold(
                onSuccess = {
                    uiStateRegister = uiStateRegister.copy(isLoading = false, isSuccess = true)
                },
                onFailure = { exception ->
                    uiStateRegister = uiStateRegister.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Registrasi gagal"
                    )
                }
            )
        }
    }

    fun resetState() {
        uiStateRegister = UIStateRegister()
    }
}