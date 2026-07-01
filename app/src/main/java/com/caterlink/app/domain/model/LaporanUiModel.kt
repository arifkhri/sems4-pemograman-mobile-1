package com.caterlink.app.domain.model

import com.caterlink.app.R

data class BulanPendapatanUi(
    val label: String,
    val pendapatan: Long,
    val isCurrent: Boolean = false
)

data class MenuTerpopulerUi(
    val nama: String,
    val kategori: String,
    val totalPorsi: Int,
    val totalPendapatan: Long,
    val iconRes: Int = R.drawable.ic_restaurant_menu
)

data class LaporanUiModel(
    val totalPendapatan: Long,
    val jumlahPesanan: Int,
    val pesananSelesai: Int,
    val rataRataPerPesanan: Long,
    val pertumbuhanPersen: Double,
    val trenBulanan: List<BulanPendapatanUi>,
    val menuTerpopuler: List<MenuTerpopulerUi>
) {
    val kosong: Boolean get() = jumlahPesanan == 0
}

fun iconForKategori(kategori: String): Int = when (kategori.lowercase()) {
    "paket box" -> R.drawable.ic_restaurant_menu
    "menu utama" -> R.drawable.ic_dapur
    "minuman" -> R.drawable.ic_info
    else -> R.drawable.ic_restaurant_menu
}
