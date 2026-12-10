package com.gas.pam_ucp2.viewmodel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.pam_ucp2.modeldata.DataHewan
import com.gas.pam_ucp2.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch

const val HEWAN_ID_ARG = "hewanId"

sealed interface StatusUiDetail {
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val message: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[HEWAN_ID_ARG])

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                val hewan = repositoryDataHewan.getSatuHewan(hewanId)
                StatusUiDetail.Success(hewan)
            } catch (e: Exception) {
                StatusUiDetail.Error(e.message ?: "Gagal memuat detail hewan")
            }
        }
    }

    suspend fun hapusHewan(): Boolean {
        return try {
            repositoryDataHewan.hapusHewan(hewanId)
            true
        } catch (e: Exception) {
            statusUiDetail = StatusUiDetail.Error(e.message ?: "Gagal menghapus data")
            false
        }
    }
}