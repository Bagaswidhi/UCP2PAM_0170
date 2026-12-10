package com.gas.pam_ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.pam_ucp2.modeldata.DataHewan
import com.gas.pam_ucp2.repositori.RepositoryAuth
import com.gas.pam_ucp2.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan>) : StatusUiHewan
    data class Error(val message: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryDataHewan: RepositoryDataHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    init {
        getSemuaHewan()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        getSemuaHewan(query)
    }

    fun getSemuaHewan(query: String = searchQuery) {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            statusUiHewan = try {
                val listHewan = repositoryDataHewan.getSemuaHewan(query)
                StatusUiHewan.Success(listHewan)
            } catch (e: Exception) {
                StatusUiHewan.Error(e.message ?: "Terjadi kesalahan saat memuat data")
            }
        }
    }

    fun hapusHewan(id: Int) {
        viewModelScope.launch {
            try {
                repositoryDataHewan.hapusHewan(id)
                getSemuaHewan()
            } catch (e: Exception) {
                statusUiHewan = StatusUiHewan.Error(e.message ?: "Gagal menghapus data")
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repositoryAuth.logout()
            onLoggedOut()
        }
    }
}