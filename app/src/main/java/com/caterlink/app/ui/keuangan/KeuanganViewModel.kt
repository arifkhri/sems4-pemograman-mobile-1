package com.caterlink.app.ui.keuangan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.local.session.SessionManager
import com.caterlink.app.data.repository.AuthRepository
import com.caterlink.app.data.repository.KeuanganRepository
import com.caterlink.app.domain.model.LaporanUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KeuanganUiState(
    val isLoading: Boolean = true,
    val laporan: LaporanUiModel? = null,
    val isPremium: Boolean = false
)

class KeuanganViewModel(
    private val keuanganRepository: KeuanganRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(KeuanganUiState())
    val uiState = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            val laporan = keuanganRepository.getLaporanBulanIni(sessionManager.idUser)
            val premium = authRepository.currentUser()?.paket == "premium"
            _uiState.update {
                it.copy(isLoading = false, laporan = laporan, isPremium = premium)
            }
        }
    }

    class Factory(
        private val keuanganRepository: KeuanganRepository,
        private val authRepository: AuthRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KeuanganViewModel(keuanganRepository, authRepository, sessionManager) as T
        }
    }
}
