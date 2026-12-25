package com.example.bimaputrafinance.ui.pembelian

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
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.formatRupiah
import com.example.bimaputrafinance.ui.common.formatTanggal
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembelianFormScreen(
    viewModel: PembelianFormViewModel,
    pembelianId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(pembelianId) {
        viewModel.resetState()
        if (pembelianId != null) {
            viewModel.loadPembelian(pembelianId)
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
                title = { Text(if (pembelianId == null) "Tambah Pembelian" else "Ubah Pembelian") },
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

            // --- Dropdown Petani ---
            var petaniExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = petaniExpanded,
                onExpandedChange = { petaniExpanded = it }
            ) {
                val selectedPetaniName = uiState.petaniList.find { it.id == uiState.petaniId }?.nama ?: ""
                OutlinedTextField(
                    value = selectedPetaniName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Petani") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = petaniExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = uiState.fieldErrors.containsKey("petaniId"),
                    supportingText = { uiState.fieldErrors["petaniId"]?.let { Text(it) } }
                )
                ExposedDropdownMenu(
                    expanded = petaniExpanded,
                    onDismissRequest = { petaniExpanded = false }
                ) {
                    uiState.petaniList.forEach { petani ->
                        DropdownMenuItem(
                            text = { Text(petani.nama) },
                            onClick = {
                                viewModel.updateField("petaniId", petani.id)
                                petaniExpanded = false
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
                label = { Text("Jumlah (kg)") },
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
                label = { Text("Harga per kg (Rp)") },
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
                onClick = { viewModel.savePembelian() },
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
