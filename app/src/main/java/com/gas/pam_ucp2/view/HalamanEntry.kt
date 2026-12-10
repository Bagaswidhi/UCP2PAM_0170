package com.gas.pam_ucp2.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.pam_ucp2.modeldata.DetailHewan
import com.gas.pam_ucp2.modeldata.UIStateHewan
import com.gas.pam_ucp2.uicontroller.route.DestinasiEntry
import com.gas.pam_ucp2.viewmodel.EntryViewModel
import com.gas.pam_ucp2.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = DestinasiEntry.title,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            errorMessage = viewModel.errorMessage,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanHewan()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    errorMessage: String?,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        FormInputHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Simpan Data", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun FormInputHewan(
    detailHewan: DetailHewan,
    onValueChange: (DetailHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    val opsiStatus = listOf("tersedia", "terjual")

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text("Nama Hewan *") },
            placeholder = { Text("Contoh: Sapi Limousin A1") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text("Jenis Hewan *") },
            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            label = { Text("Tanggal Lahir (Opsional)") },
            placeholder = { Text("YYYY-MM-DD (Contoh: 2025-05-15)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                // Hanya menerima angka agar tidak gagal saat konversi ke Int
                if (input.all { it.isDigit() }) {
                    onValueChange(detailHewan.copy(harga = input))
                }
            },
            label = { Text("Harga (Rp) *") },
            placeholder = { Text("Contoh: 18500000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Status Ketersediaan *",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                opsiStatus.forEach { opsi ->
                    FilterChip(
                        selected = detailHewan.status.equals(opsi, ignoreCase = true),
                        onClick = { onValueChange(detailHewan.copy(status = opsi)) },
                        label = {
                            Text(opsi.replaceFirstChar { it.uppercase() })
                        }
                    )
                }
            }
        }
    }
}