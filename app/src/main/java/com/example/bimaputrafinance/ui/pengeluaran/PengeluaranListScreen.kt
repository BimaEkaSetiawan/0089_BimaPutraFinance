package com.example.bimaputrafinance.ui.pengeluaran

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
import com.example.bimaputrafinance.ui.common.formatRupiah
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengeluaranListScreen(
    viewModel: PengeluaranListViewModel,
    onNavigateToForm: (String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pengeluaran Operasional") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengeluaran")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            if (uiState.errorMessage != null && !uiState.isLoading) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading) {
                    LoadingBox()
                } else if (uiState.pengeluaranList.isEmpty()) {
                    EmptyState(message = "Belum ada pengeluaran")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
                    ) {
                        items(uiState.pengeluaranList) { pengeluaran ->
                            PengeluaranItem(
                                tanggal = pengeluaran.tanggal,
                                kategori = pengeluaran.kategori,
                                nominal = pengeluaran.nominal,
                                keterangan = pengeluaran.keterangan,
                                onClick = { onNavigateToForm(pengeluaran.id) },
                                onDelete = { viewModel.confirmDelete(pengeluaran) }
                            )
                        }
                    }
                }
            }
        }

        uiState.pengeluaranToDelete?.let { pengeluaran ->
            ConfirmDialog(
                title = "Hapus Pengeluaran",
                message = "Apakah Anda yakin ingin menghapus data ini?",
                onConfirm = { viewModel.deletePengeluaran(pengeluaran.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun PengeluaranItem(
    tanggal: String,
    kategori: String,
    nominal: Long,
    keterangan: String,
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
                Text(text = formattedDate, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = kategori, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = formatRupiah(nominal), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                if (keterangan.isNotBlank()) {
                    Text(text = keterangan, style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
