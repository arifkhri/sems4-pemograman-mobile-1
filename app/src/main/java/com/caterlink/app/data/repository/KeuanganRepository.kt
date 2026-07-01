package com.caterlink.app.data.repository

import com.caterlink.app.data.local.dao.KeuanganDao
import com.caterlink.app.domain.model.BulanPendapatanUi
import com.caterlink.app.domain.model.LaporanUiModel
import com.caterlink.app.domain.model.MenuTerpopulerUi
import com.caterlink.app.domain.model.iconForKategori
import com.caterlink.app.util.TimeUtil
import kotlin.math.roundToInt

class KeuanganRepository(
    private val keuanganDao: KeuanganDao
) {

    suspend fun getLaporanBulanIni(idUser: Long): LaporanUiModel {
        val sejak = TimeUtil.startOfMonth()
        val totalPendapatan = keuanganDao.totalPendapatan(idUser, sejak)
        val jumlahPesanan = keuanganDao.jumlahPesanan(idUser, sejak)
        val selesai = keuanganDao.jumlahPesananSelesai(idUser, sejak)

        val bulanLaluStart = TimeUtil.startOfMonthOffset(1)
        val bulanLaluEnd = TimeUtil.endOfMonthOffset(1)
        val pendapatanBulanLalu = keuanganDao.totalPendapatanBetween(idUser, bulanLaluStart, bulanLaluEnd)
        val pertumbuhan = if (pendapatanBulanLalu > 0) {
            ((totalPendapatan - pendapatanBulanLalu).toDouble() / pendapatanBulanLalu) * 100.0
        } else if (totalPendapatan > 0) {
            100.0
        } else {
            0.0
        }

        val tren = (5 downTo 0).map { offset ->
            val start = TimeUtil.startOfMonthOffset(offset)
            val end = TimeUtil.endOfMonthOffset(offset)
            val nilai = keuanganDao.totalPendapatanBetween(idUser, start, end)
            BulanPendapatanUi(
                label = TimeUtil.monthLabelShort(offset),
                pendapatan = nilai,
                isCurrent = offset == 0
            )
        }.reversed()

        val populer = keuanganDao.menuTerpopuler(idUser, sejak).map {
            MenuTerpopulerUi(
                nama = it.namaMenu,
                kategori = it.kategori,
                totalPorsi = it.totalPorsi,
                totalPendapatan = it.totalPendapatan,
                iconRes = iconForKategori(it.kategori)
            )
        }

        val rata = if (selesai > 0) totalPendapatan / selesai else 0L
        return LaporanUiModel(
            totalPendapatan = totalPendapatan,
            jumlahPesanan = jumlahPesanan,
            pesananSelesai = selesai,
            rataRataPerPesanan = rata,
            pertumbuhanPersen = (pertumbuhan * 10).roundToInt() / 10.0,
            trenBulanan = tren,
            menuTerpopuler = populer
        )
    }
}
