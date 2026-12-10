package com.gas.pam_ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.gas.pam_ucp2.modeldata.DetailHewan
import com.gas.pam_ucp2.modeldata.UIStateHewan
import com.gas.pam_ucp2.modeldata.toRequestHewan
import com.gas.pam_ucp2.repositori.RepositoryDataHewan

class EntryViewModel(
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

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

    suspend fun simpanHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Pastikan nama, jenis, dan harga (> 0) terisi benar"
            return false
        }
        return try {
            repositoryDataHewan.tambahHewan(uiStateHewan.detailHewan.toRequestHewan())
            true
        } catch (e: Exception) {
            errorMessage = e.message ?: "Gagal menyimpan data ternak"
            false
        }
    }
}