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
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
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
        uiStateRegister = uiStateRegister.copy(
            username = username,
            usernameError = null,
            errorMessage = null
        )
    }

    fun updateEmail(email: String) {
        uiStateRegister = uiStateRegister.copy(
            email = email,
            emailError = null,
            errorMessage = null
        )
    }

    fun updatePassword(password: String) {
        uiStateRegister = uiStateRegister.copy(
            password = password,
            passwordError = null,
            errorMessage = null
        )
    }

    private fun validasiForm(): Boolean {
        val rawUsername = uiStateRegister.username
        val email = uiStateRegister.email.trim()
        val password = uiStateRegister.password

        val usernameErr = when {
            rawUsername.isBlank() -> "Username tidak boleh kosong"
            rawUsername.contains(" ") -> "Username tidak boleh mengandung spasi"
            rawUsername.length < 3 -> "Username minimal 3 karakter"
            else -> null
        }

        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val emailErr = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !email.contains("@") -> "Email harus mengandung tanda '@'"
            !emailRegex.matches(email) -> "Format email tidak valid (contoh: nama@email.com)"
            else -> null
        }

        val passwordErr = when {
            password.isBlank() -> "Password tidak boleh kosong"
            password.length < 8 -> "Password minimal 8 karakter"
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "Password harus kombinasi huruf dan angka"
            else -> null
        }

        uiStateRegister = uiStateRegister.copy(
            usernameError = usernameErr,
            emailError = emailErr,
            passwordError = passwordErr
        )

        return usernameErr == null && emailErr == null && passwordErr == null
    }

    fun register() {
        if (!validasiForm()) return

        val username = uiStateRegister.username.trim()
        val email = uiStateRegister.email.trim()
        val password = uiStateRegister.password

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