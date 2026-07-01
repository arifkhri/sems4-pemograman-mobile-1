package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_bahan")
data class MenuBahanEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_menu_bahan")
    val idMenuBahan: Long = 0,
    @ColumnInfo(name = "id_menu")
    val idMenu: Long,
    @ColumnInfo(name = "nama_bahan")
    val namaBahan: String,
    val jumlah: Double,
    val satuan: String,
    @ColumnInfo(name = "harga_satuan")
    val hargaSatuan: Long = 0
)
