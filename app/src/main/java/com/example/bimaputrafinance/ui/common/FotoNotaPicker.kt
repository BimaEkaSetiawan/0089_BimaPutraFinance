package com.example.bimaputrafinance.ui.common

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.bimaputrafinance.model.NotaFileManager
import java.io.File

@Composable
fun FotoNotaPicker(
    notaFileManager: NotaFileManager,
    currentFileName: String?,
    onFileSelected: (File?) -> Unit
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Laucher untuk galeri
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedFile = notaFileManager.saveUriToFile(uri)
            onFileSelected(savedFile)
        }
    }

    // Laucher untuk kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            // Karena kita mendelegasikan URI langsung dari FileProvider ke kamera,
            // fotonya sudah tersimpan di file tersebut secara otomatis.
            // Tinggal extract filenya dari URI.
            val file = File(context.filesDir, "nota/${tempPhotoUri!!.lastPathSegment}")
            if(file.exists()) {
               onFileSelected(file)
            }
        }
    }

    // Laucher untuk Izin Kamera
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        cameraPermissionGranted = isGranted
        if (!isGranted) {
            // Kita bisa nampilin Toast atau sekadar biarkan user tau dari UI
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Foto Nota (Opsional)", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(8.dp))

        if (currentFileName.isNullOrEmpty()) {
            OutlinedButton(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lampirkan Nota")
            }
        } else {
            val file = notaFileManager.getNotaFile(currentFileName)
            if (file != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = file,
                            contentDescription = "Foto Nota",
                            modifier = Modifier
                                .height(200.dp)
                                .fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TextButton(onClick = { showDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ganti")
                            }
                            TextButton(
                                onClick = { onFileSelected(null) },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hapus")
                            }
                        }
                    }
                }
            } else {
                Text("Foto tidak tersedia di perangkat ini.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { showDialog = true }) {
                    Text("Pilih Foto Lain")
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Pilih Sumber Foto") },
                text = {
                    Column {
                        if (cameraPermissionGranted) {
                            TextButton(
                                onClick = {
                                    showDialog = false
                                    val newFile = notaFileManager.createNewNotaFile()
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        newFile
                                    )
                                    tempPhotoUri = uri
                                    cameraLauncher.launch(uri)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Kamera")
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Izinkan Kamera")
                            }
                        }

                        TextButton(
                            onClick = {
                                showDialog = false
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Galeri")
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}
