package com.example.bimaputrafinance.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val localeID = Locale("id", "ID")
    val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
    val formatted = formatRupiah.format(amount)
    return formatted.replace("Rp", "Rp ")
}

fun formatTanggal(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    return date.format(formatter)
}
