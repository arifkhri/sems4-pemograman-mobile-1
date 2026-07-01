package com.caterlink.app.util

import java.text.NumberFormat
import java.util.Locale

object Formatters {

    private val localeId = Locale("in", "ID")

    fun rupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(localeId)
        return "Rp ${nf.format(amount)}"
    }

    /** Memformat jumlah bahan: hilangkan ".0" jika bilangan bulat. */
    fun jumlahSatuan(jumlah: Double, satuan: String): String {
        val angka = if (jumlah % 1.0 == 0.0) {
            jumlah.toLong().toString()
        } else {
            jumlah.toString()
        }
        return "$angka $satuan"
    }
}
