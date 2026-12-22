package com.example.bimaputrafinance.model

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class NotaFileManager(private val context: Context) {
    private val notaDir: File
        get() {
            val dir = File(context.filesDir, "nota")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }

    fun createNewNotaFile(): File {
        val timestamp = System.currentTimeMillis()
        return File(notaDir, "nota_$timestamp.jpg")
    }

    fun saveUriToFile(uri: Uri): File? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val newFile = createNewNotaFile()
            val outputStream = FileOutputStream(newFile)

            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            newFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getNotaFile(fileName: String?): File? {
        if (fileName.isNullOrEmpty()) return null
        val file = File(notaDir, fileName)
        return if (file.exists()) file else null
    }

    fun deleteNotaFile(fileName: String?) {
        if (fileName.isNullOrEmpty()) return
        val file = File(notaDir, fileName)
        if (file.exists()) {
            file.delete()
        }
    }
}
