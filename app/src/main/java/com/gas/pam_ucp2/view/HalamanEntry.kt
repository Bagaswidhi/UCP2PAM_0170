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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.pam_ucp2.R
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
                title = stringResource(DestinasiEntry.titleRes),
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
        modifier = modifier.padding(dimensionResource(R.dimen.padding_regular)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_regular))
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
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                )
            }
        }

        FormInputHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height_large))
        ) {
            Text(
                text = stringResource(R.string.btn_save),
                style = MaterialTheme.typography.titleMedium
            )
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
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.label_nama_hewan)) },
            placeholder = { Text(stringResource(R.string.placeholder_nama_hewan)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.label_jenis_hewan)) },
            placeholder = { Text(stringResource(R.string.placeholder_jenis_hewan)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            label = { Text(stringResource(R.string.label_tanggal_lahir)) },
            placeholder = { Text(stringResource(R.string.placeholder_tanggal_lahir)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    onValueChange(detailHewan.copy(harga = input))
                }
            },
            label = { Text(stringResource(R.string.label_harga)) },
            placeholder = { Text(stringResource(R.string.placeholder_harga)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))) {
            Text(
                text = stringResource(R.string.label_status_ketersediaan),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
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