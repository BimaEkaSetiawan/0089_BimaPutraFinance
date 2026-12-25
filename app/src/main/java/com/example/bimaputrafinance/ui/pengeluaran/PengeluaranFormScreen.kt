package com.example.bimaputrafinance.ui.pengeluaran

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bimaputrafinance.ui.common.formatTanggal
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengeluaranFormScreen(
    viewModel: PengeluaranFormViewModel,
    pengeluaranId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(pengeluaranId) {
        viewModel.resetState()
        if (pengeluaranId != null) {
            viewModel.loadPengeluaran(pengeluaranId)
        }
    }

    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val kategoriList = listOf("ANGKUT", "KEMASAN", "UPAH", "LAINNYA")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (pengeluaranId == null) "Tambah Pengeluaran" else "Ubah Pengeluaran") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(16.dp)
        ) {
            if (uiState.errorMessage != null && !uiState.isLoading) {
                Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- Tanggal ---
            OutlinedTextField(
                value = formatTanggal(uiState.tanggal),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (showDatePicker) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = uiState.tanggal.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                )
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                                viewModel.updateField("tanggal", selectedDate)
                            }
                            showDatePicker = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Batal")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            // --- Kategori ---
            var kategoriExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = kategoriExpanded,
                onExpandedChange = { kategoriExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.kategori,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kategoriExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = uiState.fieldErrors.containsKey("kategori"),
                    supportingText = { uiState.fieldErrors["kategori"]?.let { Text(it) } }
                )
                ExposedDropdownMenu(
                    expanded = kategoriExpanded,
                    onDismissRequest = { kategoriExpanded = false }
                ) {
                    kategoriList.forEach { kategori ->
                        DropdownMenuItem(
                            text = { Text(kategori) },
                            onClick = {
                                viewModel.updateField("kategori", kategori)
                                kategoriExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // --- Nominal ---
            OutlinedTextField(
                value = uiState.nominal,
                onValueChange = { viewModel.updateField("nominal", it) },
                label = { Text("Nominal (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("nominal"),
                supportingText = { uiState.fieldErrors["nominal"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // --- Keterangan ---
            OutlinedTextField(
                value = uiState.keterangan,
                onValueChange = { viewModel.updateField("keterangan", it) },
                label = { Text("Keterangan (Opsional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.savePengeluaran() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
