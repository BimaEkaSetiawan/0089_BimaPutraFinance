package com.example.bimaputrafinance.ui.laporan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.formatRupiah
import com.example.bimaputrafinance.ui.common.formatTanggal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    viewModel: LaporanViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showMulaiPicker by remember { mutableStateOf(false) }
    var showAkhirPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Laporan Laba Rugi") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // --- Pilih Periode ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = formatTanggal(uiState.tanggalMulai),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Mulai") },
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        IconButton(onClick = { showMulaiPicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal Mulai")
                        }
                    }
                )
                OutlinedTextField(
                    value = formatTanggal(uiState.tanggalAkhir),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Akhir") },
                    modifier = Modifier.weight(1f),
                    trailingIcon = {
                        IconButton(onClick = { showAkhirPicker = true }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal Akhir")
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.errorMessage != null && !uiState.isLoading) {
                Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- Dialog Picker ---
            if (showMulaiPicker) {
                DatePickerView(uiState.tanggalMulai, onDismiss = { showMulaiPicker = false }) {
                    viewModel.updateTanggal(mulai = it)
                    showMulaiPicker = false
                }
            }
            if (showAkhirPicker) {
                DatePickerView(uiState.tanggalAkhir, onDismiss = { showAkhirPicker = false }) {
                    viewModel.updateTanggal(akhir = it)
                    showAkhirPicker = false
                }
            }

            // --- Konten Laporan ---
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    LoadingBox()
                } else if (uiState.data != null) {
                    val data = uiState.data!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Ringkasan Pendapatan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Penjualan:")
                                        Text(formatRupiah(data.penjualan))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("HPP (Harga Pokok Penjualan):")
                                        Text(formatRupiah(data.hpp))
                                    }
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Laba Kotor:", fontWeight = FontWeight.Bold)
                                        Text(formatRupiah(data.labaKotor), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Rincian Pengeluaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    data.pengeluaranPerKategori.forEach { cat ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(cat.kategori)
                                            Text(formatRupiah(cat.total))
                                        }
                                    }
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Pengeluaran:", fontWeight = FontWeight.Bold)
                                        Text(formatRupiah(data.pengeluaranTotal), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (data.labaBersih >= 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            if (data.labaBersih >= 0) "Laba Bersih:" else "Rugi Bersih:",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (data.labaBersih >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            formatRupiah(Math.abs(data.labaBersih)),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (data.labaBersih >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Stok Akhir Periode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (data.stokAkhir.isEmpty()) {
                                Text("Tidak ada data stok.")
                            } else {
                                data.stokAkhir.forEach { item ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(item.nama)
                                        if (item.stok < 0) {
                                            Text("kurang ${Math.abs(item.stok)} kg", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("${item.stok} kg")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Informasi Tambahan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Piutang (Belum Lunas):")
                                Text(formatRupiah(data.piutang))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Utang (Belum Lunas):")
                                Text(formatRupiah(data.utang))
                            }
                            if (!data.catatan.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Catatan: ${data.catatan}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerView(initialDate: LocalDate, onDismiss: () -> Unit, onDateSelected: (LocalDate) -> Unit) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { millis ->
                    onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate())
                }
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
