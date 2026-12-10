package com.gas.pam_ucp2.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.pam_ucp2.modeldata.LoginRequest
import com.gas.pam_ucp2.repositori.RepositoryAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    val tokenFlow: Flow<String?> = repositoryAuth.tokenFlow

    fun updateEmail(email: String) {
        uiStateLogin = uiStateLogin.copy(email = email, errorMessage = null)
    }

    fun updatePassword(password: String) {
        uiStateLogin = uiStateLogin.copy(password = password, errorMessage = null)
    }

    fun login() {
        val email = uiStateLogin.email.trim()
        val password = uiStateLogin.password

        if (email.isBlank() || password.isBlank()) {
            uiStateLogin = uiStateLogin.copy(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiStateLogin = uiStateLogin.copy(isLoading = true, errorMessage = null)
            val result = repositoryAuth.login(LoginRequest(email = email, password = password))
            result.fold(
                onSuccess = {
                    uiStateLogin = uiStateLogin.copy(isLoading = false, isSuccess = true)
                },
                onFailure = { exception ->
                    uiStateLogin = uiStateLogin.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun resetState() {
        uiStateLogin = UIStateLogin()
    }
}