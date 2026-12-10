package com.gas.pam_ucp2.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gas.pam_ucp2.repositori.AplikasiDataTernak

fun CreationExtras.aplikasiDataTernak(): AplikasiDataTernak = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiDataTernak
        )

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(aplikasiDataTernak().container.repositoryAuth)
        }
        initializer {
            RegisterViewModel(aplikasiDataTernak().container.repositoryAuth)
        }
        initializer {
            HomeViewModel(
                aplikasiDataTernak().container.repositoryDataHewan,
                aplikasiDataTernak().container.repositoryAuth
            )
        }
        initializer {
            EntryViewModel(aplikasiDataTernak().container.repositoryDataHewan)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiDataTernak().container.repositoryDataHewan
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiDataTernak().container.repositoryDataHewan
            )
        }
    }
}