package com.caterlink.app.domain.model

/**
 * Wilayah domisili untuk kalkulasi estimasi biaya. Pengali harga merepresentasikan
 * perbedaan harga pangan antar wilayah (acuan hargapangan.go.id).
 */
enum class Wilayah(val label: String, val pengali: Double) {
    JAKARTA("Jakarta", 1.00),
    BANDUNG("Bandung", 0.95),
    SURABAYA("Surabaya", 0.93),
    YOGYAKARTA("Yogyakarta", 0.90),
    MEDAN("Medan", 1.05),
    MAKASSAR("Makassar", 1.02);

    companion object {
        val labels: List<String> get() = entries.map { it.label }

        fun fromLabel(label: String): Wilayah =
            entries.firstOrNull { it.label == label } ?: JAKARTA
    }
}
