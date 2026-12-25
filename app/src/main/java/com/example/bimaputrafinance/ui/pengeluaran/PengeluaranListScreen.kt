package com.example.bimaputrafinance.ui.pengeluaran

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
import com.example.bimaputrafinance.ui.common.formatRupiah
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengeluaranListScreen(
    viewModel: PengeluaranListViewModel,
    onNavigateToForm: (String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchPengeluaran()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Pengeluaran Operasional", fontWeight = FontWeight.Bold) },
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
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengeluaran")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            if (uiState.errorMessage != null && !uiState.isLoading) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.fetchPengeluaran() }) {
                        Text("Coba Lagi")
                    }
                }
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
                    
                    // Kategori Badge
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFEE2E2), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = kategori,
                            color = Color(0xFFDC2626),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = formatRupiah(nominal), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color(0xFF17327A))
                if (keterangan.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = keterangan, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFB91C1C))
            }
        }
    }
}
