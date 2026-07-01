package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.caterlink.app.data.local.entity.BahanEntity

@Dao
interface BahanDao {

    @Insert
    suspend fun insert(bahan: BahanEntity): Long

    @Insert
    suspend fun insertAll(bahan: List<BahanEntity>)

    @Query("SELECT * FROM bahan WHERE id_user = :idUser ORDER BY nama_bahan ASC")
    suspend fun getByUser(idUser: Long): List<BahanEntity>

    @Query("SELECT * FROM bahan WHERE id_user = :idUser AND nama_bahan = :nama LIMIT 1")
    suspend fun findByNama(idUser: Long, nama: String): BahanEntity?
}
