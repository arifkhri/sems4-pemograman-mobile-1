package com.caterlink.app.domain.model

data class EstimasiItem(
    val nama: String,
    val totalJumlah: Double,
    val satuan: String,
    val biaya: Long
)

data class EstimasiUiModel(
    val jumlahPorsi: Int,
    val wilayah: String,
    val items: List<EstimasiItem>,
    val totalBiaya: Long
)
