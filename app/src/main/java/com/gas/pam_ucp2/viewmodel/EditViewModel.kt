package com.gas.pam_ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.pam_ucp2.modeldata.DetailHewan
import com.gas.pam_ucp2.modeldata.UIStateHewan
import com.gas.pam_ucp2.modeldata.toRequestHewan
import com.gas.pam_ucp2.modeldata.toUIStateHewan
import com.gas.pam_ucp2.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[HEWAN_ID_ARG])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            isLoading = true
            try {
                val data = repositoryDataHewan.getSatuHewan(hewanId)
                uiStateHewan = data.toUIStateHewan(isEntryValid = true)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal memuat data untuk diedit"
            } finally {
                isLoading = false
            }
        }
    }

    private fun validasiInput(detail: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val hargaValid = (detail.harga.toIntOrNull() ?: 0) > 0
        return detail.nama.isNotBlank() &&
                detail.jenis.isNotBlank() &&
                hargaValid &&
                detail.status.isNotBlank()
    }

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    suspend fun updateHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Pastikan nama, jenis, dan harga (> 0) terisi benar"
            return false
        }
        return try {
            repositoryDataHewan.updateHewan(hewanId, uiStateHewan.detailHewan.toRequestHewan())
            true
        } catch (e: Exception) {
            errorMessage = e.message ?: "Gagal memperbarui data"
            false
        }
    }
}