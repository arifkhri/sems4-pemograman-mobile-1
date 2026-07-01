package com.caterlink.app.data.local.relation

import androidx.room.ColumnInfo

data class MenuTerpopuler(
    @ColumnInfo(name = "nama_menu")
    val namaMenu: String,
    @ColumnInfo(name = "kategori")
    val kategori: String,
    @ColumnInfo(name = "total_porsi")
    val totalPorsi: Int,
    @ColumnInfo(name = "total_pendapatan")
    val totalPendapatan: Long
)
