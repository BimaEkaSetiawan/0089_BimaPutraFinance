package com.example.bimaputrafinance.ui.pembelian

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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembelianListScreen(
    viewModel: PembelianListViewModel,
    onNavigateToForm: (String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pembelian dari Petani") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pembelian")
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
                } else if (uiState.pembelianList.isEmpty()) {
                    EmptyState(message = "Belum ada transaksi pembelian")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.pembelianList) { pembelian ->
                            PembelianItem(
                                tanggal = pembelian.tanggal,
                                petani = pembelian.petaniNama,
                                produk = pembelian.produkNama,
                                jumlah = pembelian.jumlah,
                                total = pembelian.total,
                                statusBayar = pembelian.statusBayar,
                                onClick = { onNavigateToForm(pembelian.id) },
                                onDelete = { viewModel.confirmDelete(pembelian) }
                            )
                        }
                    }
                }
            }
        }

        uiState.pembelianToDelete?.let { pembelian ->
            ConfirmDialog(
                title = "Hapus Pembelian",
                message = "Apakah Anda yakin ingin menghapus transaksi ini?",
                onConfirm = { viewModel.deletePembelian(pembelian.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun PembelianItem(
    tanggal: String,
    petani: String,
    produk: String,
    jumlah: Double,
    total: Long,
    statusBayar: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val date = LocalDate.parse(tanggal)
    val formattedDate = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formattedDate, style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = if (statusBayar == "LUNAS") "Lunas" else "Belum Lunas", 
                        style = MaterialTheme.typography.labelSmall,
                        color = if (statusBayar == "LUNAS") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$petani - $produk", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$jumlah kg", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Total: ${formatRupiah(total)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
