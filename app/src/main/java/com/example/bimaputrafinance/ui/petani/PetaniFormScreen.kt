package com.example.bimaputrafinance.ui.petani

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
fun PetaniFormScreen(
    viewModel: PetaniFormViewModel,
    petaniId: String?,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(petaniId) {
        viewModel.resetState()
        if (petaniId != null) {
            viewModel.loadPetani(petaniId)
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
                title = { Text(if (petaniId == null) "Tambah Petani" else "Ubah Petani") },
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
                label = { Text("Nama Petani") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("nama"),
                supportingText = { uiState.fieldErrors["nama"]?.let { Text(it) } },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.alamat,
                onValueChange = { viewModel.updateField("alamat", it) },
                label = { Text("Alamat") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.noHp,
                onValueChange = { viewModel.updateField("noHp", it) },
                label = { Text("Nomor HP (8-15 digit angka)") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.fieldErrors.containsKey("noHp"),
                supportingText = { uiState.fieldErrors["noHp"]?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.catatan,
                onValueChange = { viewModel.updateField("catatan", it) },
                label = { Text("Catatan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.savePetani() },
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
