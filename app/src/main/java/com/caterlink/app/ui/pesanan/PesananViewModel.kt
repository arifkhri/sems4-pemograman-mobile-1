package com.caterlink.app.ui.pesanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.local.session.SessionManager
import com.caterlink.app.data.repository.AuthRepository
import com.caterlink.app.data.repository.PesananRepository
import com.caterlink.app.domain.model.PesananUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PesananViewModel(
    private val repository: PesananRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val filter = MutableStateFlow(PesananFilter.SEMUA)

    private data class Kuota(val isPremium: Boolean = false, val transaksi: Int = 0)

    private val kuota = MutableStateFlow(Kuota())

    private val _events = Channel<PesananEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState = combine(
        repository.observePesanan(sessionManager.idUser),
        filter,
        kuota
    ) { list, selectedFilter, kuotaState ->
        val filtered = list.filter { selectedFilter.matches(it.status) }
        PesananUiState(
            isLoading = false,
            filter = selectedFilter,
            pesanan = filtered,
            emptyMessage = if (filtered.isEmpty()) "Belum ada pesanan untuk filter ini." else null,
            isPremium = kuotaState.isPremium,
            transaksiBulanIni = kuotaState.transaksi,
            batasFree = PesananRepository.BATAS_FREE
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PesananUiState()
    )

    init {
        refreshKuota()
    }

    fun refreshKuota() {
        viewModelScope.launch {
            val isPremium = authRepository.currentUser()?.paket == "premium"
            val transaksi = repository.jumlahTransaksiBulanIni(sessionManager.idUser)
            kuota.update { it.copy(isPremium = isPremium, transaksi = transaksi) }
        }
    }

    fun setFilter(newFilter: PesananFilter) {
        filter.value = newFilter
    }

    fun advanceStatus(pesanan: PesananUiModel) {
        val next = pesanan.status.next
        if (next == null) {
            sendMessage("Pesanan sudah selesai.")
            return
        }
        viewModelScope.launch {
            repository.updateStatus(pesanan.id, next)
            _events.send(
                PesananEvent.ShowMessage(
                    "Status ${pesanan.noPesanan} diperbarui ke ${next.stepLabel}. " +
                        "Notifikasi WhatsApp dikirim ke pelanggan."
                )
            )
        }
    }

    fun toggleLunas(pesanan: PesananUiModel) {
        viewModelScope.launch {
            val baruLunas = !pesanan.lunas
            repository.toggleLunas(pesanan.id, baruLunas)
            val label = if (baruLunas) "Lunas" else "Belum Lunas"
            _events.send(PesananEvent.ShowMessage("Pembayaran ${pesanan.noPesanan} diperbarui: $label."))
        }
    }

    private fun sendMessage(message: String) {
        viewModelScope.launch { _events.send(PesananEvent.ShowMessage(message)) }
    }
}
