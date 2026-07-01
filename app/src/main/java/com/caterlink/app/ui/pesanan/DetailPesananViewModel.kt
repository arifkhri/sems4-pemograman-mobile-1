package com.caterlink.app.ui.pesanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.repository.MenuRepository
import com.caterlink.app.data.repository.PesananRepository
import com.caterlink.app.domain.model.EstimasiItem
import com.caterlink.app.domain.model.PesananUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailPesananUiState(
    val pesanan: PesananUiModel? = null,
    val estimasiBahan: List<EstimasiItem> = emptyList()
)

sealed class DetailPesananEvent {
    data class ShowMessage(val message: String) : DetailPesananEvent()
}

class DetailPesananViewModel(
    private val pesananRepository: PesananRepository,
    private val menuRepository: MenuRepository,
    private val idPesanan: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailPesananUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<DetailPesananEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val pesanan = pesananRepository.getPesanan(idPesanan)
            val estimasi = pesanan?.let {
                menuRepository.aggregateBahan(it.items.map { item -> item.idMenu to item.jumlahPorsi })
            }.orEmpty()
            _uiState.update { it.copy(pesanan = pesanan, estimasiBahan = estimasi) }
        }
    }

    fun updateStatus() {
        val current = _uiState.value.pesanan ?: return
        val next = current.status.next
        if (next == null) {
            sendMessage("Pesanan sudah selesai.")
            return
        }
        viewModelScope.launch {
            pesananRepository.updateStatus(current.id, next)
            sendMessage(
                "Status diperbarui ke ${next.stepLabel}. " +
                    "Notifikasi WhatsApp dikirim ke pelanggan."
            )
            load()
        }
    }

    fun generateInvoice() {
        viewModelScope.launch {
            pesananRepository.generateInvoice(idPesanan)
                .onSuccess { nomor ->
                    sendMessage("Invoice $nomor berhasil dibuat.")
                }
                .onFailure { e ->
                    val msg = when (e.message) {
                        "Invoice sudah dibuat" -> "Invoice untuk pesanan ini sudah ada."
                        else -> e.message ?: "Gagal membuat invoice."
                    }
                    sendMessage(msg)
                }
        }
    }

    private fun sendMessage(message: String) {
        viewModelScope.launch { _events.send(DetailPesananEvent.ShowMessage(message)) }
    }

    class Factory(
        private val pesananRepository: PesananRepository,
        private val menuRepository: MenuRepository,
        private val idPesanan: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailPesananViewModel(pesananRepository, menuRepository, idPesanan) as T
        }
    }
}
