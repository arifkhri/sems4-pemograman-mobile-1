package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detail_pesanan")
data class DetailPesananEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_detail")
    val idDetail: Long = 0,
    @ColumnInfo(name = "id_pesanan")
    val idPesanan: Long,
    @ColumnInfo(name = "id_menu")
    val idMenu: Long,
    @ColumnInfo(name = "nama_menu")
    val namaMenu: String,
    @ColumnInfo(name = "jumlah_porsi")
    val jumlahPorsi: Int,
    val subtotal: Long
)
