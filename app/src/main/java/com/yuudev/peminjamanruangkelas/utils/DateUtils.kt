package com.yuudev.peminjamanruangkelas.utils

import java.text.SimpleDateFormat
import java.util.Locale

fun formatTanggal(
    tanggal: String
): String {

    return try {

        val input = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.US
        )

        val output = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        output.format(
            input.parse(tanggal)!!
        )

    } catch (e: Exception) {

        tanggal

    }

}