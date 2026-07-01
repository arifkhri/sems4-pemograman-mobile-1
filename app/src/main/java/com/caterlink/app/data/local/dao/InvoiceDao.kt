package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.caterlink.app.data.local.entity.InvoiceEntity

@Dao
interface InvoiceDao {

    @Query("SELECT COUNT(*) FROM invoice WHERE id_pesanan = :idPesanan")
    suspend fun countByPesanan(idPesanan: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(invoice: InvoiceEntity): Long
}
