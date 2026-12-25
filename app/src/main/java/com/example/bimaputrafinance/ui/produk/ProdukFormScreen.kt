package com.example.bimaputrafinance.ui.produk

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukFormScreen(
    viewModel: ProdukFormViewModel,
    produkId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(produkId) {
        viewModel.resetState()
        if (produkId != null) {
            viewModel.loadProduk(produkId)
        }
    }

    val context = LocalContext.current

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (produkId == null) "Tambah Produk" else "Ubah Produk") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .imePadding()
                .padding(16.dp)
        ) {
            if (uiState.errorMessage != null && !uiState.isLoading) {
                Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = uiState.nama,
                onValueChange = { viewModel.updateField("nama", it) },
                label = { Text("Nama Produk / Grade") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("nama"),
                supportingText = { uiState.fieldErrors["nama"]?.let { Text(it) } },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.hargaBeli,
                onValueChange = { viewModel.updateField("hargaBeli", it) },
                label = { Text("Harga Beli (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("hargaBeli"),
                supportingText = { uiState.fieldErrors["hargaBeli"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.hargaJual,
                onValueChange = { viewModel.updateField("hargaJual", it) },
                label = { Text("Harga Jual (Rp)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("hargaJual"),
                supportingText = { uiState.fieldErrors["hargaJual"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.saveProduk() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
