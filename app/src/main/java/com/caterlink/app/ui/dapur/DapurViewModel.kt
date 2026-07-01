package com.caterlink.app.ui.dapur

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.local.session.SessionManager
import com.caterlink.app.data.repository.MenuRepository
import com.caterlink.app.domain.model.MenuUiModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DapurUiState(
    val isLoading: Boolean = true,
    val menu: List<MenuUiModel> = emptyList()
)

class DapurViewModel(
    menuRepository: MenuRepository,
    sessionManager: SessionManager
) : ViewModel() {

    val uiState = menuRepository.observeMenu(sessionManager.idUser)
        .map { DapurUiState(isLoading = false, menu = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DapurUiState()
        )

    class Factory(
        private val menuRepository: MenuRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DapurViewModel(menuRepository, sessionManager) as T
        }
    }
}
