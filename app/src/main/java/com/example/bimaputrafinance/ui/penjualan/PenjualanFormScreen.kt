package com.example.bimaputrafinance.ui.penjualan

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bimaputrafinance.model.NotaFileManager
import com.example.bimaputrafinance.ui.common.FotoNotaPicker
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.formatRupiah
import com.example.bimaputrafinance.ui.common.formatTanggal

import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenjualanFormScreen(
    viewModel: PenjualanFormViewModel,
    notaFileManager: NotaFileManager,
    penjualanId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(penjualanId) {
        viewModel.resetState()
        if (penjualanId != null) {
            viewModel.loadPenjualan(penjualanId)
        }
    }

    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    if (uiState.isMasterDataLoading) {
        LoadingBox()
        return
    }

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (penjualanId == null) "Tambah Penjualan" else "Ubah Penjualan") },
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
            // Menampilkan error termasuk pesan dari server misal "Stok tidak cukup"
            if (uiState.errorMessage != null && !uiState.isLoading) {
                Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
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

            // --- Dropdown Pelanggan ---
            var pelangganExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = pelangganExpanded,
                onExpandedChange = { pelangganExpanded = it }
            ) {
                val selectedPelangganName = uiState.pelangganList.find { it.id == uiState.pelangganId }?.nama ?: ""
                OutlinedTextField(
                    value = selectedPelangganName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Pelanggan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pelangganExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = uiState.fieldErrors.containsKey("pelangganId"),
                    supportingText = { uiState.fieldErrors["pelangganId"]?.let { Text(it) } }
                )
                ExposedDropdownMenu(
                    expanded = pelangganExpanded,
                    onDismissRequest = { pelangganExpanded = false }
                ) {
                    uiState.pelangganList.forEach { pelanggan ->
                        DropdownMenuItem(
                            text = { Text(pelanggan.nama) },
                            onClick = {
                                viewModel.updateField("pelangganId", pelanggan.id)
                                pelangganExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // --- Dropdown Produk ---
            var produkExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = produkExpanded,
                onExpandedChange = { produkExpanded = it }
            ) {
                val selectedProdukName = uiState.produkList.find { it.id == uiState.produkId }?.nama ?: ""
                OutlinedTextField(
                    value = selectedProdukName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Produk/Grade") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = produkExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = uiState.fieldErrors.containsKey("produkId"),
                    supportingText = { uiState.fieldErrors["produkId"]?.let { Text(it) } }
                )
                ExposedDropdownMenu(
                    expanded = produkExpanded,
                    onDismissRequest = { produkExpanded = false }
                ) {
                    uiState.produkList.forEach { produk ->
                        DropdownMenuItem(
                            text = { Text(produk.nama) },
                            onClick = {
                                viewModel.updateField("produkId", produk.id)
                                produkExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // --- Jumlah (kg) ---
            OutlinedTextField(
                value = uiState.jumlah,
                onValueChange = { viewModel.updateField("jumlah", it) },
                label = { Text("Jumlah Terjual (kg)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("jumlah"),
                supportingText = { uiState.fieldErrors["jumlah"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            // --- Harga ---
            OutlinedTextField(
                value = uiState.harga,
                onValueChange = { viewModel.updateField("harga", it) },
                label = { Text("Harga Jual per kg (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("harga"),
                supportingText = { uiState.fieldErrors["harga"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // --- Status Bayar ---
            var statusExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it }
            ) {
                OutlinedTextField(
                    value = if (uiState.statusBayar == "LUNAS") "Lunas" else "Belum Lunas",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status Pembayaran") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Lunas") },
                        onClick = {
                            viewModel.updateField("statusBayar", "LUNAS")
                            statusExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Belum Lunas") },
                        onClick = {
                            viewModel.updateField("statusBayar", "BELUM_LUNAS")
                            statusExpanded = false
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // --- Foto Nota (A09) ---
            FotoNotaPicker(
                notaFileManager = notaFileManager,
                currentFileName = uiState.fotoNota,
                onFileSelected = { file ->
                    viewModel.updateField("fotoNota", file?.name)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- Total Pratinjau ---
            val jumlahDouble = uiState.jumlah.toDoubleOrNull() ?: 0.0
            val hargaLong = uiState.harga.toLongOrNull() ?: 0L
            val totalPreview = (jumlahDouble * hargaLong).toLong()
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total (Dihitung Server):", style = MaterialTheme.typography.labelMedium, color = Color(0xFF1D4ED8))
                    Text(formatRupiah(totalPreview), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.savePenjualan() },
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

