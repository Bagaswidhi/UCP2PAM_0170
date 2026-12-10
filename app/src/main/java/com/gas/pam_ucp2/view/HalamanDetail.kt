package com.gas.pam_ucp2.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.pam_ucp2.R
import com.gas.pam_ucp2.modeldata.DataHewan
import com.gas.pam_ucp2.uicontroller.route.DestinasiDetail
import com.gas.pam_ucp2.viewmodel.DetailViewModel
import com.gas.pam_ucp2.viewmodel.PenyediaViewModel
import com.gas.pam_ucp2.viewmodel.StatusUiDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getSatuHewan()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val status = viewModel.statusUiDetail
            if (status is StatusUiDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(status.hewan.id) },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.cd_edit_hewan)
                    )
                }
            }
        }
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetail) {
            is StatusUiDetail.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is StatusUiDetail.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = status.message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    Button(onClick = { viewModel.getSatuHewan() }) {
                        Text(stringResource(R.string.btn_reload))
                    }
                }
            }

            is StatusUiDetail.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(dimensionResource(R.dimen.padding_regular))
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_regular))
                ) {
                    KartuDetailHewan(hewan = status.hewan)

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height_medium))
                    ) {
                        Text(
                            text = stringResource(R.string.btn_delete_hewan),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_detail_title)) },
            text = { Text(stringResource(R.string.dialog_delete_detail_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        coroutineScope.launch {
                            if (viewModel.hapusHewan()) {
                                navigateBack()
                            }
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun KartuDetailHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_regular)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            BarisDetail(
                label = stringResource(R.string.detail_id_ternak),
                nilai = stringResource(R.string.detail_id_format, hewan.id)
            )
            HorizontalDivider()
            BarisDetail(
                label = stringResource(R.string.detail_nama_hewan),
                nilai = hewan.nama
            )
            HorizontalDivider()
            BarisDetail(
                label = stringResource(R.string.detail_jenis),
                nilai = hewan.jenis
            )
            HorizontalDivider()
            BarisDetail(
                label = stringResource(R.string.detail_tanggal_lahir),
                nilai = hewan.tanggalLahir?.ifBlank { stringResource(R.string.detail_empty_dash) }
                    ?: stringResource(R.string.detail_empty_dash)
            )
            HorizontalDivider()
            BarisDetail(
                label = stringResource(R.string.detail_harga),
                nilai = stringResource(R.string.currency_rupiah_format, formatAngka(hewan.harga))
            )
            HorizontalDivider()
            BarisDetail(
                label = stringResource(R.string.detail_status),
                nilai = hewan.status.replaceFirstChar { it.uppercase() }
            )
        }
    }
}

@Composable
private fun BarisDetail(
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}