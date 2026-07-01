package com.caterlink.app.domain.model

import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.relation.MenuWithBahan

data class BahanUiModel(
    val nama: String,
    val jumlah: Double,
    val satuan: String,
    val hargaSatuan: Long
) {
    val subtotalPerPorsi: Long
        get() = (jumlah * hargaSatuan).toLong()
}

data class MenuUiModel(
    val id: Long,
    val nama: String,
    val deskripsi: String,
    val hargaPorsi: Long,
    val gambarUrl: String?,
    val bahan: List<BahanUiModel>
) {
    val jumlahBahan: Int get() = bahan.size
    val biayaBahanPerPorsi: Long get() = bahan.sumOf { it.subtotalPerPorsi }
}

fun MenuWithBahan.toUiModel(): MenuUiModel = MenuUiModel(
    id = menu.idMenu,
    nama = menu.namaMenu,
    deskripsi = menu.deskripsi,
    hargaPorsi = menu.hargaPorsi,
    gambarUrl = menu.gambarUrl,
    bahan = bahan.map { it.toUiModel() }
)

fun MenuBahanEntity.toUiModel(): BahanUiModel = BahanUiModel(
    nama = namaBahan,
    jumlah = jumlah,
    satuan = satuan,
    hargaSatuan = hargaSatuan
)
