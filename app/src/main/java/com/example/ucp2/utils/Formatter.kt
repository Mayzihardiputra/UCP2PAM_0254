package com.example.ucp2.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val localeId: Locale = Locale.forLanguageTag("id-ID")

/** 15000000 -> "Rp15.000.000" */
fun formatRupiah(value: Int): String {
    val format = NumberFormat.getCurrencyInstance(localeId)
    format.maximumFractionDigits = 0
    return format.format(value)
}

/** "2024-01-15" -> "15 Januari 2024" (jika gagal parsing, kembalikan apa adanya) */
fun formatTanggal(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "-"
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val output = SimpleDateFormat("d MMMM yyyy", localeId)
        output.format(input.parse(isoDate.take(10))!!)
    } catch (e: Exception) {
        isoDate
    }
}

/** Waktu dari DatePicker (millis UTC) -> "YYYY-MM-DD" sesuai format backend */
fun millisToIsoDate(millis: Long): String {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(millis))
}

/** Tanggal hari ini (zona waktu HP) dalam format "YYYY-MM-DD" */
fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** "YYYY-MM-DD" -> millis UTC (untuk nilai awal DatePicker) */
fun isoDateToMillis(isoDate: String?): Long? {
    if (isoDate.isNullOrBlank()) return null
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        format.parse(isoDate.take(10))?.time
    } catch (e: Exception) {
        null
    }
}
