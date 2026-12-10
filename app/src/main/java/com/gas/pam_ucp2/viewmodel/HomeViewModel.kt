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

    private var daftarHewanAsli: List<DataHewan> = emptyList()

    init {
        getSemuaHewan()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        if (statusUiHewan is StatusUiHewan.Success) {
            terapkanFilter(query)
        }
    }

    private fun terapkanFilter(query: String) {
        val kataKunci = query.trim()
        val hasilFilter = if (kataKunci.isEmpty()) {
            daftarHewanAsli
        } else {
            daftarHewanAsli.filter { hewan ->
                hewan.nama.contains(kataKunci, ignoreCase = true) ||
                        hewan.jenis.contains(kataKunci, ignoreCase = true) ||
                        hewan.status.contains(kataKunci, ignoreCase = true)
            }
        }
        statusUiHewan = StatusUiHewan.Success(hasilFilter)
    }

    fun getSemuaHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            try {
                daftarHewanAsli = repositoryDataHewan.getSemuaHewan()
                terapkanFilter(searchQuery)
            } catch (e: Exception) {
                statusUiHewan = StatusUiHewan.Error(e.message ?: "Terjadi kesalahan saat memuat data")
            }
        }
    }

    fun refreshDanResetSearch() {
        searchQuery = ""
        getSemuaHewan()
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