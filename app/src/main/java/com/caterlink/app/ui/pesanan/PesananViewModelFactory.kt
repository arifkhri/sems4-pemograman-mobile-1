package com.caterlink.app.ui.pesanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.caterlink.app.data.local.session.SessionManager
import com.caterlink.app.data.repository.AuthRepository
import com.caterlink.app.data.repository.PesananRepository

class PesananViewModelFactory(
    private val repository: PesananRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PesananViewModel::class.java)) {
            return PesananViewModel(repository, authRepository, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
