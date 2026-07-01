package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bahan")
data class BahanEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_bahan")
    val idBahan: Long = 0,
    @ColumnInfo(name = "id_user")
    val idUser: Long,
    @ColumnInfo(name = "nama_bahan")
    val namaBahan: String,
    val satuan: String,
    @ColumnInfo(name = "harga_satuan")
    val hargaSatuan: Long,
    val stok: Double = 0.0
)
