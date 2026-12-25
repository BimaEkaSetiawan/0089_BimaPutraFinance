package com.example.bimaputrafinance.ui.produk

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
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
fun ProdukListScreen(
    viewModel: ProdukListViewModel,
    onNavigateToForm: (String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchProduk(uiState.searchQuery)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Master Produk", fontWeight = FontWeight.Bold) },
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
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
                    Button(onClick = { viewModel.fetchProduk(uiState.searchQuery) }) {
                        Text("Coba Lagi")
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    LoadingBox()
                } else if (uiState.produkList.isEmpty()) {
                    EmptyState(message = "Data produk kosong")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.produkList) { produk ->
                            ProdukItem(
                                name = produk.nama,
                                hargaBeli = produk.hargaBeli,
                                hargaJual = produk.hargaJual,
                                stok = produk.stok,
                                satuan = produk.satuan,
                                onClick = { onNavigateToForm(produk.id) }
                            )
                        }
                    }
                }
            }
        }

        uiState.produkToDelete?.let { produk ->
            ConfirmDialog(
                title = "Hapus Produk",
                message = "Apakah Anda yakin ingin menghapus produk '${produk.nama}'?",
                onConfirm = { viewModel.deleteProduk(produk.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun ProdukItem(
    name: String,
    hargaBeli: Long,
    hargaJual: Long,
    stok: Double,
    satuan: String,
    onClick: () -> Unit
) {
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F172A))
                    
                    // Stock Badge
                    val badgeBg = if (stok < 0) Color(0xFFFEE2E2) else Color(0xFFEFF6FF)
                    val badgeTextColor = if (stok < 0) Color(0xFFB91C1C) else Color(0xFF1D4ED8)
                    val displaySatuan = if (satuan.isBlank() || satuan.toDoubleOrNull() != null) "kg" else satuan
                    Box(
                        modifier = Modifier
                            .background(badgeBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Stok: ${df.format(stok)} $displaySatuan",
                            color = badgeTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Harga Beli: ${formatRupiah(hargaBeli)}", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
                Text(text = "Harga Jual: ${formatRupiah(hargaJual)}", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onClick) {
                Icon(Icons.Default.Edit, contentDescription = "Ubah Produk", tint = Color(0xFF17327A))
            }
        }
    }
}
