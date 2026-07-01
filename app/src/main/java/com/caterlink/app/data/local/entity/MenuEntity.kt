package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu")
data class MenuEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_menu")
    val idMenu: Long = 0,
    @ColumnInfo(name = "id_user")
    val idUser: Long,
    @ColumnInfo(name = "nama_menu")
    val namaMenu: String,
    val deskripsi: String = "",
    @ColumnInfo(name = "harga_porsi")
    val hargaPorsi: Long,
    val kategori: String = "Menu Utama",
    @ColumnInfo(name = "gambar_url")
    val gambarUrl: String? = null,
    val status: String = "aktif"
)
