package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pesanan")
data class PesananEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_pesanan")
    val idPesanan: Long = 0,
    @ColumnInfo(name = "id_user")
    val idUser: Long,
    @ColumnInfo(name = "id_pelanggan")
    val idPelanggan: Long,
    @ColumnInfo(name = "no_pesanan")
    val noPesanan: String,
    val status: String = "konfirmasi",
    @ColumnInfo(name = "status_pembayaran")
    val statusPembayaran: String = "belum_bayar",
    @ColumnInfo(name = "metode_pembayaran")
    val metodePembayaran: String = "",
    @ColumnInfo(name = "total_harga")
    val totalHarga: Long = 0,
    val catatan: String = "",
    @ColumnInfo(name = "alamat_kirim")
    val alamatKirim: String = "",
    @ColumnInfo(name = "tanggal_pesan")
    val tanggalPesan: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "tanggal_kirim")
    val tanggalKirim: String = "",
    @ColumnInfo(name = "jam_tiba")
    val jamTiba: String = ""
)
