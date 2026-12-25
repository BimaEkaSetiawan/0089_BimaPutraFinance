package com.example.bimaputrafinance.ui.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.bimaputrafinance.ui.common.ConfirmDialog
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    viewModel: BerandaViewModel,
    onNavigateToPetani: () -> Unit,
    onNavigateToPelanggan: () -> Unit,
    onNavigateToProduk: () -> Unit,
    onNavigateToPembelian: () -> Unit,
    onNavigateToPenjualan: () -> Unit,
    onNavigateToPengeluaran: () -> Unit,
    onNavigateToLaporan: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchStok()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            // 1. Header Profil
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profil", tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Halo,", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Owner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("UD. Bima Putra", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("Sistem Pencatatan Keuangan", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 2. Hero Card Ringkasan Stok
            item {
                val navyGradient = Brush.linearGradient(listOf(Color(0xFF17327A), Color(0xFF1E3A8A)))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(navyGradient)
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Inventory, contentDescription = "Inventory", tint = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ringkasan Stok Kentang Granola", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Terkini", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            if (uiState.isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else if (uiState.errorMessage != null) {
                                Column {
                                    Text(uiState.errorMessage!!, color = Color(0xFFFCA5A5))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = { viewModel.fetchStok() }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF17327A))) {
                                        Text("Coba Lagi")
                                    }
                                }
                            } else {
                                val df = DecimalFormat("#,###.##", DecimalFormatSymbols(Locale("id", "ID")))
                                Text("Total Stok: ${df.format(uiState.stokTotal)} kg", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Prepare sub-cards
                                    val grades = listOf("Super", "Sedang", "Kecil")
                                    grades.forEach { gradeName ->
                                        val stokItem = uiState.stokItems.find { it.nama.contains(gradeName, ignoreCase = true) }
                                        val stok = stokItem?.stok ?: 0.0
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                                .padding(8.dp)
                                        ) {
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.size(6.dp).background(Color.White, CircleShape))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(gradeName, color = Color.White, fontSize = 12.sp)
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("${df.format(stok)} kg", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 3. Menu Utama & Transaksi
            item {
                Text("Menu Utama & Transaksi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuCard(
                        title = "Data Petani",
                        subtitle = "Kelola & cari data pemasok",
                        icon = Icons.Default.Agriculture,
                        iconTint = Color(0xFF16A34A),
                        onClick = onNavigateToPetani,
                        modifier = Modifier.weight(1f)
                    )
                    MenuCard(
                        title = "Data Pelanggan",
                        subtitle = "Tujuan suplai kentang",
                        icon = Icons.Default.Storefront,
                        iconTint = Color(0xFFD97706),
                        onClick = onNavigateToPelanggan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuCard(
                        title = "Data Produk",
                        subtitle = "Super, Sedang, Kecil & harga",
                        icon = Icons.Default.Category,
                        iconTint = Color(0xFF2563EB),
                        onClick = onNavigateToProduk,
                        modifier = Modifier.weight(1f)
                    )
                    MenuCard(
                        title = "Pembelian",
                        subtitle = "Catat transaksi & tambah stok",
                        icon = Icons.Default.ShoppingCart,
                        iconTint = Color(0xFF16A34A),
                        onClick = onNavigateToPembelian,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuCard(
                        title = "Penjualan",
                        subtitle = "Catat suplai & kurangi stok",
                        icon = Icons.Default.Sell,
                        iconTint = Color(0xFFD97706),
                        onClick = onNavigateToPenjualan,
                        modifier = Modifier.weight(1f)
                    )
                    MenuCard(
                        title = "Pengeluaran",
                        subtitle = "Angkut, kemasan, upah",
                        icon = Icons.Default.Payments,
                        iconTint = Color(0xFFDC2626),
                        onClick = onNavigateToPengeluaran,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                MenuCard(
                    title = "Laporan Laba Rugi",
                    subtitle = "HPP, laba bersih & ekspor CSV",
                    icon = Icons.Default.Assessment,
                    iconTint = Color(0xFF4F46E5),
                    onClick = onNavigateToLaporan,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 4. Tombol Keluar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { showLogoutDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        @Suppress("DEPRECATION")
                        Icon(Icons.Default.Logout, contentDescription = "Keluar", tint = Color(0xFFB91C1C))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keluar", color = Color(0xFFB91C1C), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showLogoutDialog) {
            ConfirmDialog(
                title = "Konfirmasi Keluar",
                message = "Apakah Anda yakin ingin keluar dari aplikasi?",
                confirmText = "Keluar",
                onConfirm = {
                    showLogoutDialog = false
                    onLogout()
                },
                onDismiss = { showLogoutDialog = false }
            )
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), lineHeight = 16.sp)
        }
    }
}
