package com.example.bimaputrafinance.ui.produk

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bimaputrafinance.ui.common.ConfirmDialog
import com.example.bimaputrafinance.ui.common.EmptyState
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.common.SearchField
import com.example.bimaputrafinance.ui.common.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukListScreen(
    viewModel: ProdukListViewModel,
    onNavigateToForm: (String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Master Produk") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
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
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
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
                                onClick = { onNavigateToForm(produk.id) },
                                onDelete = { viewModel.confirmDelete(produk) }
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
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Harga Beli: ${formatRupiah(hargaBeli)}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Harga Jual: ${formatRupiah(hargaJual)}", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                
                if (stok < 0) {
                    Text(text = "Stok: kurang ${Math.abs(stok)} $satuan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                } else {
                    Text(text = "Stok: $stok $satuan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
