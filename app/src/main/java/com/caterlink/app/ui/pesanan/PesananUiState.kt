package com.caterlink.app.ui.pesanan

import com.caterlink.app.domain.model.PesananUiModel
import com.caterlink.app.domain.model.StatusPesanan

enum class PesananFilter(val label: String) {
    SEMUA("Semua"),
    PERLU_DIPROSES("Perlu Diproses"),
    SEDANG_MASAK("Sedang Masak");

    fun matches(status: StatusPesanan): Boolean = when (this) {
        SEMUA -> true
        PERLU_DIPROSES -> status == StatusPesanan.EMPTY || status == StatusPesanan.KONFIRMASI
        SEDANG_MASAK -> status == StatusPesanan.MASAK
    }
}

data class PesananUiState(
    val isLoading: Boolean = true,
    val filter: PesananFilter = PesananFilter.SEMUA,
    val pesanan: List<PesananUiModel> = emptyList(),
    val emptyMessage: String? = null,
    val isPremium: Boolean = false,
    val transaksiBulanIni: Int = 0,
    val batasFree: Int = 0
) {
    /** Tampilkan banner kuota bila pengguna Free sudah mendekati/melewati batas. */
    val tampilkanBannerKuota: Boolean
        get() = !isPremium && transaksiBulanIni >= batasFree
}

sealed class PesananEvent {
    data class ShowMessage(val message: String) : PesananEvent()
}
