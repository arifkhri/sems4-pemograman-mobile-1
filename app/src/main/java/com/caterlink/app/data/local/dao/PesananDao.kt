package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.caterlink.app.data.local.entity.DetailPesananEntity
import com.caterlink.app.data.local.entity.PelangganEntity
import com.caterlink.app.data.local.entity.PesananEntity
import com.caterlink.app.data.local.relation.PesananWithDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface PesananDao {

    @Transaction
    @Query("SELECT * FROM pesanan WHERE id_user = :idUser ORDER BY tanggal_pesan DESC")
    fun observePesanan(idUser: Long): Flow<List<PesananWithDetail>>

    @Transaction
    @Query("SELECT * FROM pesanan WHERE id_pesanan = :idPesanan LIMIT 1")
    suspend fun getPesananWithDetail(idPesanan: Long): PesananWithDetail?

    @Transaction
    @Query("SELECT * FROM pesanan WHERE id_user = :idUser AND status = 'selesai' ORDER BY tanggal_pesan DESC")
    suspend fun getSelesai(idUser: Long): List<PesananWithDetail>

    @Query("UPDATE pesanan SET status = :status WHERE id_pesanan = :idPesanan")
    suspend fun updateStatus(idPesanan: Long, status: String)

    @Query("UPDATE pesanan SET status_pembayaran = :status WHERE id_pesanan = :idPesanan")
    suspend fun updateStatusPembayaran(idPesanan: Long, status: String)

    @Query("SELECT COUNT(*) FROM pesanan WHERE id_user = :idUser AND tanggal_pesan >= :sejak")
    suspend fun countSejak(idUser: Long, sejak: Long): Int

    @Insert
    suspend fun insertPelanggan(pelanggan: PelangganEntity): Long

    @Query("SELECT * FROM pelanggan WHERE no_wa = :noWa LIMIT 1")
    suspend fun findPelangganByWa(noWa: String): PelangganEntity?

    @Insert
    suspend fun insertPesanan(pesanan: PesananEntity): Long

    @Insert
    suspend fun insertDetail(detail: List<DetailPesananEntity>)

    @Transaction
    suspend fun insertPesananLengkap(
        pesanan: PesananEntity,
        detail: List<DetailPesananEntity>
    ): Long {
        val id = insertPesanan(pesanan)
        insertDetail(detail.map { it.copy(idDetail = 0, idPesanan = id) })
        return id
    }
}
