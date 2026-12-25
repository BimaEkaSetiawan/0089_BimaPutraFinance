package com.example.bimaputrafinance.ui.penjualan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.bimaputrafinance.ui.common.ConfirmDialog
import com.example.bimaputrafinance.ui.common.EmptyState
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.SearchField
import com.example.bimaputrafinance.ui.common.formatRupiah
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenjualanListScreen(
    viewModel: PenjualanListViewModel,
    onNavigateToForm: (String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchPenjualan(uiState.searchQuery)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Penjualan ke Pasar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToForm(null) },
                containerColor = Color(0xFF17327A),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Penjualan")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            SearchField(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.padding(16.dp)
            )

            if (uiState.errorMessage != null && !uiState.isLoading) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.fetchPenjualan(uiState.searchQuery) }) {
                        Text("Coba Lagi")
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    LoadingBox()
                } else if (uiState.penjualanList.isEmpty()) {
                    EmptyState(message = "Belum ada transaksi penjualan")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.penjualanList) { penjualan ->
                            PenjualanItem(
                                tanggal = penjualan.tanggal,
                                pelanggan = penjualan.pelangganNama,
                                produk = penjualan.produkNama,
                                jumlah = penjualan.jumlah,
                                total = penjualan.total,
                                statusBayar = penjualan.statusBayar,
                                onClick = { onNavigateToForm(penjualan.id) },
                                onDelete = { viewModel.confirmDelete(penjualan) }
                            )
                        }
                    }
                }
            }
        }

        uiState.penjualanToDelete?.let { penjualan ->
            ConfirmDialog(
                title = "Hapus Penjualan",
                message = "Apakah Anda yakin ingin menghapus transaksi ini?",
                onConfirm = { viewModel.deletePenjualan(penjualan.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun PenjualanItem(
    tanggal: String,
    pelanggan: String,
    produk: String,
    jumlah: Double,
    total: Long,
    statusBayar: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val date = LocalDate.parse(tanggal)
    val formattedDate = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    val df = DecimalFormat("#,###.##", DecimalFormatSymbols(Locale("id", "ID")))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = formattedDate, style = MaterialTheme.typography.labelMedium, color = Color(0xFF64748B))
                    
                    // Status Badge
                    val isLunas = statusBayar == "LUNAS"
                    val badgeBg = if (isLunas) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                    val badgeTextColor = if (isLunas) Color(0xFF16A34A) else Color(0xFFD97706)
                    
                    Box(
                        modifier = Modifier
                            .background(badgeBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isLunas) "LUNAS" else "BELUM LUNAS",
                            color = badgeTextColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "$pelanggan • $produk", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "${df.format(jumlah)} kg", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
                    Text(text = formatRupiah(total), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color(0xFF17327A))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFB91C1C))
            }
        }
    }
}
