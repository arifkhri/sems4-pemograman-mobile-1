package com.caterlink.app.domain.model

import com.caterlink.app.data.local.relation.PesananWithDetail

data class ItemPesananUi(
    val idMenu: Long,
    val namaMenu: String,
    val jumlahPorsi: Int,
    val subtotal: Long
)

data class PesananUiModel(
    val id: Long,
    val noPesanan: String,
    val namaPelanggan: String,
    val noWaPelanggan: String,
    val alamatKirim: String,
    val status: StatusPesanan,
    val lunas: Boolean,
    val metodePembayaran: String,
    val totalHarga: Long,
    val catatan: String,
    val tanggalKirim: String,
    val jamTiba: String,
    val items: List<ItemPesananUi>,
    val gambarUrl: String? = null
) {
    val ringkasan: String
        get() = items.firstOrNull()?.let { "${it.jumlahPorsi}x ${it.namaMenu}" } ?: "-"

    val waktuKirim: String
        get() = listOf(tanggalKirim, jamTiba).filter { it.isNotBlank() }.joinToString(", ")

    val canMarkLunas: Boolean
        get() = !lunas && metodePembayaran.equals("COD", ignoreCase = true)
}

fun PesananWithDetail.toUiModel(): PesananUiModel = PesananUiModel(
    id = pesanan.idPesanan,
    noPesanan = pesanan.noPesanan,
    namaPelanggan = pelanggan?.nama ?: "Pelanggan",
    noWaPelanggan = pelanggan?.noWa ?: "",
    alamatKirim = pesanan.alamatKirim.ifBlank { pelanggan?.alamat ?: "" },
    status = StatusPesanan.from(pesanan.status),
    lunas = pesanan.statusPembayaran == "lunas",
    metodePembayaran = pesanan.metodePembayaran,
    totalHarga = pesanan.totalHarga,
    catatan = pesanan.catatan,
    tanggalKirim = pesanan.tanggalKirim,
    jamTiba = pesanan.jamTiba,
    items = detail.map { ItemPesananUi(it.idMenu, it.namaMenu, it.jumlahPorsi, it.subtotal) }
)
