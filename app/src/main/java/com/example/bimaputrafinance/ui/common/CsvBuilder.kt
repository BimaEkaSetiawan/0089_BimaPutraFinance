package com.example.bimaputrafinance.ui.common

import com.example.bimaputrafinance.model.LaporanResponse
import com.example.bimaputrafinance.model.TransaksiLaporan
import java.lang.StringBuilder

object CsvBuilder {
    
    fun build(transaksi: List<TransaksiLaporan>, ringkasan: LaporanResponse): String {
        val builder = StringBuilder()
        
        // --- Header Transaksi ---
        builder.append("tanggal,jenis,pihak,produk,jumlah,harga,total,status_bayar\n")
        
        // --- Baris Transaksi ---
        transaksi.forEach { t ->
            builder.append(escape(t.tanggal)).append(",")
            builder.append(escape(t.jenis)).append(",")
            builder.append(escape(t.pihak)).append(",")
            builder.append(escape(t.produk)).append(",")
            builder.append(t.jumlah).append(",")
            builder.append(t.harga).append(",")
            builder.append(t.total).append(",")
            builder.append(escape(t.statusBayar)).append("\n")
        }
        
        builder.append("\n\n") // Jeda antar bagian
        
        // --- Baris Ringkasan Laporan ---
        builder.append("Ringkasan Laba Rugi\n")
        builder.append("Total Penjualan,").append(ringkasan.penjualan).append("\n")
        builder.append("Harga Pokok Penjualan (HPP),").append(ringkasan.hpp).append("\n")
        builder.append("Laba Kotor,").append(ringkasan.labaKotor).append("\n")
        builder.append("Total Pengeluaran Operasional,").append(ringkasan.pengeluaranTotal).append("\n")
        builder.append("Laba / Rugi Bersih,").append(ringkasan.labaBersih).append("\n")
        
        return builder.toString()
    }
    
    // Sesuai RFC 4180: karakter koma, kutip ganda, atau baris baru harus di-escape
    private fun escape(value: String): String {
        val containsSpecialChars = value.contains(",") || value.contains("\"") || value.contains("\n")
        if (!containsSpecialChars) {
            return value
        }
        val escapedValue = value.replace("\"", "\"\"")
        return "\"$escapedValue\""
    }
}
