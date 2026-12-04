package com.example.bimaputrafinance.ui.beranda

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BerandaScreen(
    onNavigateToPetani: () -> Unit,
    onNavigateToPelanggan: () -> Unit,
    onNavigateToProduk: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Beranda")
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onNavigateToPetani,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data Petani")
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNavigateToPelanggan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data Pelanggan/Pasar")
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNavigateToProduk,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data Produk")
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Keluar")
        }
    }
}



