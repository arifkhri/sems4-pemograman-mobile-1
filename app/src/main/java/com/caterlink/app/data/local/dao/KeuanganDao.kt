package com.caterlink.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.caterlink.app.data.local.relation.MenuTerpopuler

@Dao
interface KeuanganDao {

    @Query(
        "SELECT COALESCE(SUM(total_harga), 0) FROM pesanan " +
            "WHERE id_user = :idUser AND status = 'selesai' AND tanggal_pesan >= :sejak AND tanggal_pesan < :sampai"
    )
    suspend fun totalPendapatanBetween(idUser: Long, sejak: Long, sampai: Long): Long

    @Query(
        "SELECT COALESCE(SUM(total_harga), 0) FROM pesanan " +
            "WHERE id_user = :idUser AND status = 'selesai' AND tanggal_pesan >= :sejak"
    )
    suspend fun totalPendapatan(idUser: Long, sejak: Long): Long

    @Query(
        "SELECT COUNT(*) FROM pesanan " +
            "WHERE id_user = :idUser AND tanggal_pesan >= :sejak"
    )
    suspend fun jumlahPesanan(idUser: Long, sejak: Long): Int

    @Query(
        "SELECT COUNT(*) FROM pesanan " +
            "WHERE id_user = :idUser AND status = 'selesai' AND tanggal_pesan >= :sejak"
    )
    suspend fun jumlahPesananSelesai(idUser: Long, sejak: Long): Int

    @Query(
        "SELECT d.nama_menu AS nama_menu, " +
            "COALESCE(m.kategori, 'Menu Utama') AS kategori, " +
            "SUM(d.jumlah_porsi) AS total_porsi, " +
            "SUM(d.subtotal) AS total_pendapatan " +
            "FROM detail_pesanan d " +
            "INNER JOIN pesanan p ON p.id_pesanan = d.id_pesanan " +
            "LEFT JOIN menu m ON m.id_menu = d.id_menu " +
            "WHERE p.id_user = :idUser AND p.tanggal_pesan >= :sejak " +
            "GROUP BY d.nama_menu, m.kategori " +
            "ORDER BY total_porsi DESC " +
            "LIMIT 5"
    )
    suspend fun menuTerpopuler(idUser: Long, sejak: Long): List<MenuTerpopuler>
}
