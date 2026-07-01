package com.caterlink.app.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.caterlink.app.R

object WhatsAppQrHelper {

    fun saveQrToGallery(context: Context): Boolean {
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_qr_wa_placeholder) ?: return false
        val bitmap = drawable.toBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "caterlink-wa-qr.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CaterLink")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return true
    }

    fun openWhatsApp(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
