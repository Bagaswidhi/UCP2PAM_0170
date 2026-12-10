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

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private val hewanId: Int = checkNotNull(savedStateHandle[HEWAN_ID_ARG])

    init {
        viewModelScope.launch {
            isLoading = true
            try {
                val data = repositoryDataHewan.getSatuHewan(hewanId)
                val initialState = data.toUIStateHewan()
                uiStateHewan = initialState.copy(
                    hargaError = cekErrorHarga(initialState.detailHewan.harga),
                    isEntryValid = validasiInput(initialState.detailHewan)
                )
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal memuat data untuk diedit"
            } finally {
                isLoading = false
            }
        }
    }

    private fun cekErrorHarga(hargaText: String): String? {
        if (hargaText.isBlank()) return null
        val nominal = hargaText.toLongOrNull() ?: return "Nominal harga terlalu besar"
        return when {
            nominal < EntryViewModel.MIN_HARGA -> "Harga minimal Rp 10.000"
            nominal > EntryViewModel.MAX_HARGA -> "Harga maksimal Rp 1.000.000.000"
            else -> null
        }
    }

    private fun validasiInput(detail: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val nominal = detail.harga.toLongOrNull() ?: 0L
        val hargaValid = nominal in EntryViewModel.MIN_HARGA..EntryViewModel.MAX_HARGA
        return detail.nama.isNotBlank() &&
                detail.jenis.isNotBlank() &&
                hargaValid &&
                detail.status.isNotBlank()
    }

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            hargaError = cekErrorHarga(detailHewan.harga),
            isEntryValid = validasiInput(detailHewan)
        )
    }

    suspend fun updateHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Pastikan nama, jenis, dan harga (Rp 10.000 - Rp 1 Miliar) terisi benar"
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