package com.caterlink.app.ui

import com.caterlink.app.R
import com.caterlink.app.domain.model.StatusPesanan

/** Pemetaan status pesanan ke teks chip dan warna (resource id). */
object StatusVisual {

    fun chipLabel(status: StatusPesanan): String = when (status) {
        StatusPesanan.EMPTY -> "BARU"
        StatusPesanan.KONFIRMASI -> "MENUNGGU"
        StatusPesanan.MASAK -> "DIPROSES"
        StatusPesanan.KIRIM -> "DIKIRIM"
        StatusPesanan.SELESAI -> "SELESAI"
    }

    fun chipTextColor(status: StatusPesanan): Int = when (status) {
        StatusPesanan.EMPTY -> R.color.status_empty
        StatusPesanan.KONFIRMASI -> R.color.status_pending
        StatusPesanan.MASAK -> R.color.status_cooking
        StatusPesanan.KIRIM -> R.color.status_delivery
        StatusPesanan.SELESAI -> R.color.status_done
    }

    fun chipBgColor(status: StatusPesanan): Int = when (status) {
        StatusPesanan.EMPTY -> R.color.status_empty_bg
        StatusPesanan.KONFIRMASI -> R.color.status_pending_bg
        StatusPesanan.MASAK -> R.color.status_cooking_bg
        StatusPesanan.KIRIM -> R.color.status_delivery_bg
        StatusPesanan.SELESAI -> R.color.status_done_bg
    }
}
