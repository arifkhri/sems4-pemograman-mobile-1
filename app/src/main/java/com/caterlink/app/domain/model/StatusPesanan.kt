package com.caterlink.app.domain.model

/**
 * Status pesanan: Empty -> Konfirmasi -> Masak -> Kirim -> Selesai.
 * Setiap status mengetahui aksi lanjutan dan status berikutnya.
 */
enum class StatusPesanan(
    val key: String,
    val stepLabel: String,
    val nextActionLabel: String?
) {
    EMPTY("empty", "Baru", "Konfirmasi"),
    KONFIRMASI("konfirmasi", "Konfirmasi", "Memasak"),
    MASAK("masak", "Masak", "Dikirim"),
    KIRIM("kirim", "Kirim", "Selesai"),
    SELESAI("selesai", "Selesai", null);

    val next: StatusPesanan?
        get() = when (this) {
            EMPTY -> KONFIRMASI
            KONFIRMASI -> MASAK
            MASAK -> KIRIM
            KIRIM -> SELESAI
            SELESAI -> null
        }

    /** Index langkah di stepper (0..4). */
    val stepIndex: Int
        get() = when (this) {
            EMPTY -> 0
            KONFIRMASI -> 1
            MASAK -> 2
            KIRIM -> 3
            SELESAI -> 4
        }

    companion object {
        fun from(key: String): StatusPesanan =
            entries.firstOrNull { it.key == key } ?: EMPTY
    }
}
