package com.gas.pam_ucp2.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
            hargaError = uiStateHewan.hargaError,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputHewan(
    detailHewan: DetailHewan,
    hargaError: String?,
    onValueChange: (DetailHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    val opsiStatus = listOf("tersedia", "terjual")
    val opsiJenis = stringArrayResource(R.array.opsi_jenis_hewan)

    var expandedJenis by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateInteractionSource = remember { MutableInteractionSource() }
    LaunchedEffect(dateInteractionSource) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                showDatePicker = true
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // 1. Nama Hewan
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.label_nama_hewan)) },
            placeholder = { Text(stringResource(R.string.placeholder_nama_hewan)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Dropdown Jenis Hewan Ternak
        ExposedDropdownMenuBox(
            expanded = expandedJenis,
            onExpandedChange = { expandedJenis = !expandedJenis },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = detailHewan.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_jenis_hewan)) },
                placeholder = { Text(stringResource(R.string.placeholder_pilih_jenis)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJenis)
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedJenis,
                onDismissRequest = { expandedJenis = false }
            ) {
                opsiJenis.forEach { jenisItem ->
                    DropdownMenuItem(
                        text = { Text(jenisItem) },
                        onClick = {
                            onValueChange(detailHewan.copy(jenis = jenisItem))
                            expandedJenis = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // 3. Tanggal Lahir dengan DatePickerDialog
        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = {},
            readOnly = true,
            interactionSource = dateInteractionSource,
            label = { Text(stringResource(R.string.label_tanggal_lahir)) },
            placeholder = { Text(stringResource(R.string.placeholder_pilih_tanggal)) },
            trailingIcon = {
                Row {
                    if (detailHewan.tanggalLahir.isNotEmpty()) {
                        IconButton(
                            onClick = { onValueChange(detailHewan.copy(tanggalLahir = "")) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.cd_hapus_tanggal)
                            )
                        }
                    }
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = stringResource(R.string.cd_pilih_tanggal)
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 4. Harga dengan Validasi Batas Aman & Pratinjau Rupiah
        val nominalInt = detailHewan.harga.toIntOrNull()
        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() } && input.length <= 10) {
                    onValueChange(detailHewan.copy(harga = input))
                }
            },
            label = { Text(stringResource(R.string.label_harga)) },
            placeholder = { Text(stringResource(R.string.placeholder_harga)) },
            isError = hargaError != null,
            supportingText = {
                if (hargaError != null) {
                    Text(
                        text = hargaError,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (nominalInt != null && nominalInt > 0) {
                    Text(
                        text = stringResource(R.string.helper_harga_format, formatAngka(nominalInt)),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 5. Status Ketersediaan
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

    // Dialog Kalender (Maksimal Hari Ini)
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseTanggalKeMillis(detailHewan.tanggalLahir),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= System.currentTimeMillis()
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onValueChange(detailHewan.copy(tanggalLahir = formatMillisKeTanggal(millis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatMillisKeTanggal(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

private fun parseTanggalKeMillis(tanggal: String): Long? {
    if (tanggal.isBlank() || tanggal == "0000-00-00") return null
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        formatter.parse(tanggal)?.time
    } catch (e: Exception) {
        null
    }
}