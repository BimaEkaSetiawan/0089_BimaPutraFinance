package com.example.bimaputrafinance.ui.laporan

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bimaputrafinance.ui.common.CsvBuilder
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.formatRupiah
import com.example.bimaputrafinance.ui.common.formatTanggal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    viewModel: LaporanViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showMulaiPicker by remember { mutableStateOf(false) }
    var showAkhirPicker by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Launcher untuk CreateDocument (Simpan File CSV)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val transaksi = viewModel.fetchTransaksiLaporanSync()
                    if (transaksi != null && uiState.data != null) {
                        val csvContent = CsvBuilder.build(transaksi, uiState.data!!)
                        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                            outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
                        }
                        snackbarHostState.showSnackbar("Ekspor CSV Berhasil disimpan.")
                    } else {
                        snackbarHostState.showSnackbar("Gagal mengekspor: Data transaksi tidak tersedia.")
                    }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Gagal menyimpan berkas: ${e.message}")
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Laporan Laba Rugi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // --- Pilih Periode ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Periode Laporan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formatTanggal(uiState.tanggalMulai),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Mulai") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                IconButton(onClick = { showMulaiPicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal Mulai", tint = Color(0xFF17327A))
                                }
                            }
                        )
                        OutlinedTextField(
                            value = formatTanggal(uiState.tanggalAkhir),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Akhir") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                IconButton(onClick = { showAkhirPicker = true }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal Akhir", tint = Color(0xFF17327A))
                                }
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.errorMessage != null && !uiState.isLoading) {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.updateTanggal(null, null) }) {
                        Text("Coba Lagi")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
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

            // --- Tombol Ekspor CSV ---
            Button(
                onClick = {
                    if (uiState.data == null) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Laporan kosong, tidak ada yang diekspor.")
                        }
                    } else if (uiState.data!!.penjualan == 0L && uiState.data!!.hpp == 0L && uiState.data!!.pengeluaranTotal == 0L) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Periode ini tidak ada transaksi. Batal ekspor CSV.")
                        }
                    } else {
                        val format = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                        val usulanNama = "laporan_${uiState.tanggalMulai.format(format)}_${uiState.tanggalAkhir.format(format)}.csv"
                        exportLauncher.launch(usulanNama)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF17327A), contentColor = Color.White),
                enabled = !uiState.isLoading
            ) {
                Icon(Icons.Default.Download, contentDescription = "Ekspor CSV", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ekspor CSV", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // --- Konten Laporan ---
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    LoadingBox()
                } else if (uiState.data != null) {
                    val data = uiState.data!!
                    val isLaba = data.labaBersih >= 0
                    val df = DecimalFormat("#,###.##", DecimalFormatSymbols(Locale("id", "ID")))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Kartu Utama Laba / Rugi Bersih
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (isLaba) Color(0xFFBBF7D0) else Color(0xFFFECACA), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isLaba) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                )
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = if (isLaba) "LABA BERSIH" else "RUGI BERSIH",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLaba) Color(0xFF16A34A) else Color(0xFFB91C1C)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatRupiah(Math.abs(data.labaBersih)),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLaba) Color(0xFF15803D) else Color(0xFF991B1B)
                                    )
                                }
                            }
                        }

                        // 2. Ringkasan Pendapatan
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Ringkasan Pendapatan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Penjualan", color = Color(0xFF64748B))
                                        Text(formatRupiah(data.penjualan), fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("HPP (Harga Pokok Penjualan)", color = Color(0xFF64748B))
                                        Text(formatRupiah(data.hpp), fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Laba Kotor", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                        Text(formatRupiah(data.labaKotor), fontWeight = FontWeight.Bold, color = Color(0xFF17327A))
                                    }
                                }
                            }
                        }

                        // 3. Rincian Pengeluaran
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Rincian Pengeluaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (data.pengeluaranPerKategori.isEmpty()) {
                                        Text("Tidak ada pengeluaran", color = Color(0xFF64748B), style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        data.pengeluaranPerKategori.forEach { cat ->
                                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(cat.kategori, color = Color(0xFF64748B))
                                                Text(formatRupiah(cat.total), fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                            }
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Pengeluaran", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                        Text(formatRupiah(data.pengeluaranTotal), fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                    }
                                }
                            }
                        }

                        // 4. Stok Akhir Periode
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Stok Akhir Periode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (data.stokAkhir.isEmpty()) {
                                        Text("Tidak ada data stok.", color = Color(0xFF64748B), style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        data.stokAkhir.forEach { item ->
                                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(item.nama, color = Color(0xFF0F172A))
                                                Text("${df.format(item.stok)} kg", fontWeight = FontWeight.Bold, color = Color(0xFF17327A))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Informasi Tambahan (Piutang & Utang)
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Informasi Piutang & Utang", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Piutang (Belum Lunas)", color = Color(0xFF64748B))
                                        Text(formatRupiah(data.piutang), fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Utang (Belum Lunas)", color = Color(0xFF64748B))
                                        Text(formatRupiah(data.utang), fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
                                    }
                                }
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
fun DatePickerView(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = datePickerState.selectedDateMillis
                if (millis != null) {
                    val selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                    onDateSelected(selectedDate)
                }
            }) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
