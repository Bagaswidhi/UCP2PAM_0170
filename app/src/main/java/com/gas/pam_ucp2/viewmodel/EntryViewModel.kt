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

    companion object {
        const val MIN_HARGA = 10_000
        const val MAX_HARGA = 1_000_000_000
    }

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private fun cekErrorHarga(hargaText: String): String? {
        if (hargaText.isBlank()) return null
        val nominal = hargaText.toLongOrNull() ?: return "Nominal harga terlalu besar"
        return when {
            nominal < MIN_HARGA -> "Harga minimal Rp 10.000"
            nominal > MAX_HARGA -> "Harga maksimal Rp 1.000.000.000"
            else -> null
        }
    }

    private fun validasiInput(detail: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val nominal = detail.harga.toLongOrNull() ?: 0L
        val hargaValid = nominal in MIN_HARGA..MAX_HARGA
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

    suspend fun simpanHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Pastikan nama, jenis, dan harga (Rp 10.000 - Rp 1 Miliar) terisi benar"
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