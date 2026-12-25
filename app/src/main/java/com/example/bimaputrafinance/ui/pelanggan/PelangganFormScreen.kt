package com.example.bimaputrafinance.ui.pelanggan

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
fun PelangganFormScreen(
    viewModel: PelangganFormViewModel,
    pelangganId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(pelangganId) {
        viewModel.resetState()
        if (pelangganId != null) {
            viewModel.loadPelanggan(pelangganId)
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
                title = { Text(if (pelangganId == null) "Tambah Pelanggan" else "Ubah Pelanggan") },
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
                label = { Text("Nama Pelanggan / Pasar") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("nama"),
                supportingText = { uiState.fieldErrors["nama"]?.let { Text(it) } },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.lokasi,
                onValueChange = { viewModel.updateField("lokasi", it) },
                label = { Text("Lokasi") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.kontak,
                onValueChange = { viewModel.updateField("kontak", it) },
                label = { Text("Kontak (8-15 digit angka)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("kontak"),
                supportingText = { uiState.fieldErrors["kontak"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.jenis,
                onValueChange = { viewModel.updateField("jenis", it) },
                label = { Text("Jenis") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.savePelanggan() },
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
