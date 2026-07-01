package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pelanggan")
data class PelangganEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_pelanggan")
    val idPelanggan: Long = 0,
    val nama: String,
    @ColumnInfo(name = "no_wa")
    val noWa: String,
    val alamat: String = ""
)
