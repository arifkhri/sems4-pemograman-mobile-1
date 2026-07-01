package com.caterlink.app.data.repository

import com.caterlink.app.data.local.dao.InvoiceDao
import com.caterlink.app.data.local.dao.MenuDao
import com.caterlink.app.data.local.dao.PesananDao
import com.caterlink.app.data.local.entity.InvoiceEntity
import com.caterlink.app.data.local.relation.PesananWithDetail
import com.caterlink.app.domain.model.PesananUiModel
import com.caterlink.app.domain.model.StatusPesanan
import com.caterlink.app.domain.model.toUiModel
import com.caterlink.app.util.TimeUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PesananRepository(
    private val pesananDao: PesananDao,
    private val invoiceDao: InvoiceDao,
    private val menuDao: MenuDao
) {

    fun observePesanan(idUser: Long): Flow<List<PesananUiModel>> =
        pesananDao.observePesanan(idUser).mapLatest { list ->
            list.map { enrich(it) }
        }

    suspend fun getPesanan(idPesanan: Long): PesananUiModel? =
        pesananDao.getPesananWithDetail(idPesanan)?.let { enrich(it) }

    suspend fun getInvoices(idUser: Long): List<PesananUiModel> =
        pesananDao.getSelesai(idUser).map { enrich(it) }

    suspend fun updateStatus(idPesanan: Long, status: StatusPesanan) {
        pesananDao.updateStatus(idPesanan, status.key)
    }

    suspend fun toggleLunas(idPesanan: Long, lunas: Boolean) {
        val status = if (lunas) "lunas" else "belum_bayar"
        pesananDao.updateStatusPembayaran(idPesanan, status)
    }

    suspend fun generateInvoice(idPesanan: Long): Result<String> {
        val pesanan = getPesanan(idPesanan)
            ?: return Result.failure(IllegalStateException("Pesanan tidak ditemukan"))
        if (invoiceDao.countByPesanan(idPesanan) > 0) {
            return Result.failure(IllegalStateException("Invoice sudah dibuat"))
        }
        val nomor = "INV/${pesanan.noPesanan}"
        invoiceDao.insert(
            InvoiceEntity(
                idPesanan = idPesanan,
                nomorInvoice = nomor,
                totalTagihan = pesanan.totalHarga
            )
        )
        return Result.success(nomor)
    }

    /** Jumlah transaksi bulan berjalan (untuk batas kuota paket Free). */
    suspend fun jumlahTransaksiBulanIni(idUser: Long): Int =
        pesananDao.countSejak(idUser, TimeUtil.startOfMonth())

    private suspend fun enrich(relation: PesananWithDetail): PesananUiModel {
        val model = relation.toUiModel()
        val idMenu = relation.detail.firstOrNull()?.idMenu ?: return model
        val url = menuDao.getGambarUrl(idMenu)
        return model.copy(gambarUrl = url)
    }

    companion object {
        const val BATAS_FREE = 15
    }
}
