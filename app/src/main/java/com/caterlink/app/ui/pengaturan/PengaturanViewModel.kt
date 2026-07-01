package com.caterlink.app.ui.pengaturan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.local.entity.UserEntity
import com.caterlink.app.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class PengaturanUiState(
    val user: UserEntity? = null
)

sealed class PengaturanEvent {
    data object Saved : PengaturanEvent()
    data object LoggedOut : PengaturanEvent()
    data object AccountDeleted : PengaturanEvent()
}

class PengaturanViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PengaturanUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<PengaturanEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = PengaturanUiState(user = authRepository.currentUser())
        }
    }

    fun simpanProfil(
        namaBisnis: String,
        namaPemilik: String,
        email: String,
        noTelepon: String
    ) {
        val current = _uiState.value.user ?: return
        viewModelScope.launch {
            val updated = current.copy(
                namaBisnis = namaBisnis,
                namaPemilik = namaPemilik,
                email = email,
                noWa = noTelepon
            )
            authRepository.updateUser(updated)
            _uiState.value = PengaturanUiState(user = updated)
            _events.send(PengaturanEvent.Saved)
        }
    }

    fun logout() {
        authRepository.logout()
        viewModelScope.launch { _events.send(PengaturanEvent.LoggedOut) }
    }

    fun hapusAkun() {
        viewModelScope.launch {
            authRepository.deleteAccount()
            _events.send(PengaturanEvent.AccountDeleted)
        }
    }

    class Factory(
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PengaturanViewModel(authRepository) as T
        }
    }
}
