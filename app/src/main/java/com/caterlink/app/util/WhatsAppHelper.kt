package com.caterlink.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppHelper {

    /** Membuka chat WhatsApp ke nomor pelanggan via link wa.me. */
    fun openChat(context: Context, nomor: String, pesan: String = "") {
        val normalized = nomor.filter { it.isDigit() }
        if (normalized.isBlank()) {
            Toast.makeText(context, "Nomor WhatsApp tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        val url = buildString {
            append("https://wa.me/")
            append(normalized)
            if (pesan.isNotBlank()) {
                append("?text=")
                append(Uri.encode(pesan))
            }
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    fun call(context: Context, nomor: String) {
        if (nomor.isBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$nomor")))
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak dapat melakukan panggilan", Toast.LENGTH_SHORT).show()
        }
    }
}
