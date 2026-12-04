package com.example.bimaputrafinance.ui.pelanggan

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelangganListScreen(
    viewModel: PelangganListViewModel,
    onNavigateToForm: (String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Master Pelanggan/Pasar") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pelanggan")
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
                } else if (uiState.pelangganList.isEmpty()) {
                    EmptyState(message = "Data pelanggan kosong")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.pelangganList) { pelanggan ->
                            PelangganItem(
                                name = pelanggan.nama,
                                location = pelanggan.lokasi,
                                type = pelanggan.jenis,
                                phone = pelanggan.kontak,
                                onClick = { onNavigateToForm(pelanggan.id) },
                                onDelete = { viewModel.confirmDelete(pelanggan) }
                            )
                        }
                    }
                }
            }
        }

        uiState.pelangganToDelete?.let { pelanggan ->
            ConfirmDialog(
                title = "Hapus Pelanggan",
                message = "Apakah Anda yakin ingin menghapus data pelanggan '${pelanggan.nama}'?",
                onConfirm = { viewModel.deletePelanggan(pelanggan.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun PelangganItem(
    name: String,
    location: String,
    type: String,
    phone: String,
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
                if (location.isNotBlank()) {
                    Text(text = location, style = MaterialTheme.typography.bodyMedium)
                }
                if (type.isNotBlank()) {
                    Text(text = "Jenis: $type", style = MaterialTheme.typography.bodySmall)
                }
                if (phone.isNotBlank()) {
                    Text(text = phone, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
