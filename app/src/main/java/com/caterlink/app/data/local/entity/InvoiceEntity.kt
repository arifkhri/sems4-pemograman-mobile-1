package com.caterlink.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoice")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_invoice")
    val idInvoice: Long = 0,
    @ColumnInfo(name = "id_pesanan")
    val idPesanan: Long,
    @ColumnInfo(name = "nomor_invoice")
    val nomorInvoice: String,
    @ColumnInfo(name = "tanggal_invoice")
    val tanggalInvoice: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "total_tagihan")
    val totalTagihan: Long
)
