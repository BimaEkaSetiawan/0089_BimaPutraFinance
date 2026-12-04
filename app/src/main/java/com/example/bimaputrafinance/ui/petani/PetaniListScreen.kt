package com.example.bimaputrafinance.ui.petani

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
fun PetaniListScreen(
    viewModel: PetaniListViewModel,
    onNavigateToForm: (String?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Master Petani") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Petani")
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
                } else if (uiState.petaniList.isEmpty()) {
                    EmptyState(message = "Data petani kosong")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp) // ruang untuk FAB
                    ) {
                        items(uiState.petaniList) { petani ->
                            PetaniItem(
                                name = petani.nama,
                                address = petani.alamat,
                                phone = petani.noHp,
                                onClick = { onNavigateToForm(petani.id) },
                                onDelete = { viewModel.confirmDelete(petani) }
                            )
                        }
                    }
                }
            }
        }

        uiState.petaniToDelete?.let { petani ->
            ConfirmDialog(
                title = "Hapus Petani",
                message = "Apakah Anda yakin ingin menghapus data petani '${petani.nama}'?",
                onConfirm = { viewModel.deletePetani(petani.id) },
                onDismiss = { viewModel.dismissDeleteDialog() }
            )
        }
    }
}

@Composable
fun PetaniItem(
    name: String,
    address: String,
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
                if (address.isNotBlank()) {
                    Text(text = address, style = MaterialTheme.typography.bodyMedium)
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
