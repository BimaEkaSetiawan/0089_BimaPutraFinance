package com.example.bimaputrafinance.ui.beranda

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

@Composable
fun BerandaScreen(
    viewModel: BerandaViewModel,
    onNavigateToPetani: () -> Unit,
    onNavigateToPelanggan: () -> Unit,
    onNavigateToProduk: () -> Unit,
    onNavigateToPembelian: () -> Unit,
    onNavigateToPenjualan: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Memuat ulang stok setiap kali kembali ke halaman ini (ON_RESUME)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchStok()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sistem Keuangan UD. Bima Putra", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // --- Ringkasan Stok ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Ringkasan Stok", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else if (uiState.errorMessage != null) {
                    Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
                } else {
                    Text("Total Stok: ${uiState.stokTotal} kg", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (uiState.stokItems.isEmpty()) {
                        Text("Belum ada data stok produk.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        // Tampilkan stok tiap grade (karena datanya mungkin panjang, ditaruh di dalam Column)
                        uiState.stokItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = item.nama)
                                Text(text = "${item.stok} kg", fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))

        // --- Menu Aplikasi (bisa discroll bila layarnya kecil) ---
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Button(onClick = onNavigateToPetani, modifier = Modifier.fillMaxWidth()) {
                    Text("Data Petani")
                }
            }
            item {
                Button(onClick = onNavigateToPelanggan, modifier = Modifier.fillMaxWidth()) {
                    Text("Data Pelanggan/Pasar")
                }
            }
            item {
                Button(onClick = onNavigateToProduk, modifier = Modifier.fillMaxWidth()) {
                    Text("Data Produk")
                }
            }
            item {
                Button(onClick = onNavigateToPembelian, modifier = Modifier.fillMaxWidth()) {
                    Text("Pembelian dari Petani")
                }
            }
            item {
                Button(onClick = onNavigateToPenjualan, modifier = Modifier.fillMaxWidth()) {
                    Text("Penjualan ke Pasar")
                }
            }
            item {
                // Menu Pengeluaran & Laporan disiapkan tombolnya, tapi fungsinya nanti di A07 dan A08
                Button(onClick = { /* TODO A07 */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Pengeluaran Operasional")
                }
            }
            item {
                Button(onClick = { /* TODO A08 */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Laporan Laba Rugi")
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Keluar")
                }
            }
        }
    }
}





