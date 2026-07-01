package com.caterlink.app.data.repository

import com.caterlink.app.data.local.dao.BahanDao
import com.caterlink.app.data.local.dao.MenuDao
import com.caterlink.app.data.local.entity.MenuBahanEntity
import com.caterlink.app.data.local.entity.MenuEntity
import com.caterlink.app.domain.model.EstimasiItem
import com.caterlink.app.domain.model.EstimasiUiModel
import com.caterlink.app.domain.model.MenuUiModel
import com.caterlink.app.domain.model.Wilayah
import com.caterlink.app.domain.model.toUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToLong

class MenuRepository(
    private val menuDao: MenuDao,
    private val bahanDao: BahanDao
) {

    fun observeMenu(idUser: Long): Flow<List<MenuUiModel>> =
        menuDao.observeMenu(idUser).map { list -> list.map { it.toUiModel() } }

    suspend fun getMenu(idMenu: Long): MenuUiModel? =
        menuDao.getMenuWithBahan(idMenu)?.toUiModel()

    suspend fun saveMenu(
        idMenu: Long,
        idUser: Long,
        nama: String,
        harga: Long,
        deskripsi: String,
        gambarUrl: String?,
        bahan: List<MenuBahanEntity>
    ): Long {
        val menu = MenuEntity(
            idMenu = idMenu,
            idUser = idUser,
            namaMenu = nama,
            deskripsi = deskripsi,
            hargaPorsi = harga,
            gambarUrl = gambarUrl
        )
        // Lengkapi harga satuan bahan dari master bila belum diisi.
        val resolved = bahan.map { b ->
            if (b.hargaSatuan > 0) {
                b
            } else {
                val master = bahanDao.findByNama(idUser, b.namaBahan)
                b.copy(hargaSatuan = master?.hargaSatuan ?: 0)
            }
        }
        return menuDao.saveMenuWithBahan(menu, resolved)
    }

    suspend fun deleteMenu(idMenu: Long) = menuDao.deleteMenu(idMenu)

    /** Agregasi kebutuhan bahan untuk sebuah pesanan (gabungan beberapa menu × porsi). */
    suspend fun aggregateBahan(items: List<Pair<Long, Int>>): List<EstimasiItem> {
        val acc = LinkedHashMap<String, EstimasiItem>()
        for ((idMenu, porsi) in items) {
            val menu = menuDao.getMenuWithBahan(idMenu) ?: continue
            for (b in menu.bahan) {
                val key = "${b.namaBahan}|${b.satuan}"
                val tambahJumlah = b.jumlah * porsi
                val tambahBiaya = (b.jumlah * b.hargaSatuan * porsi).toLong()
                val existing = acc[key]
                acc[key] = if (existing == null) {
                    EstimasiItem(b.namaBahan, tambahJumlah, b.satuan, tambahBiaya)
                } else {
                    existing.copy(
                        totalJumlah = existing.totalJumlah + tambahJumlah,
                        biaya = existing.biaya + tambahBiaya
                    )
                }
            }
        }
        return acc.values.toList()
    }

    /** Hitung estimasi kebutuhan & biaya bahan untuk sejumlah porsi pada wilayah tertentu. */
    suspend fun hitungEstimasi(idMenu: Long, jumlahPorsi: Int, wilayah: Wilayah): EstimasiUiModel? {
        val menu = menuDao.getMenuWithBahan(idMenu) ?: return null
        val porsi = jumlahPorsi.coerceAtLeast(1)
        val items = menu.bahan.map { b ->
            val totalJumlah = b.jumlah * porsi
            val biaya = (b.jumlah * b.hargaSatuan * porsi * wilayah.pengali).roundToLong()
            EstimasiItem(
                nama = b.namaBahan,
                totalJumlah = totalJumlah,
                satuan = b.satuan,
                biaya = biaya
            )
        }
        return EstimasiUiModel(
            jumlahPorsi = porsi,
            wilayah = wilayah.label,
            items = items,
            totalBiaya = items.sumOf { it.biaya }
        )
    }
}
