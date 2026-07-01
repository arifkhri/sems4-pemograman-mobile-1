package com.caterlink.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caterlink.app.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun login(identitas: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.login(identitas, password)
            _uiState.update { it.copy(isLoading = false) }
            result
                .onSuccess { _events.send(AuthEvent.LoginSuccess) }
                .onFailure { _events.send(AuthEvent.ShowMessage(it.message ?: "Gagal masuk")) }
        }
    }

    fun loginWithGoogle() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.loginWithGoogleStub()
            _uiState.update { it.copy(isLoading = false) }
            result
                .onSuccess { _events.send(AuthEvent.LoginSuccess) }
                .onFailure { _events.send(AuthEvent.ShowMessage(it.message ?: "Gagal masuk")) }
        }
    }

    fun register(namaBisnis: String, email: String, noWa: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.register(namaBisnis, email, noWa, password)
            _uiState.update { it.copy(isLoading = false) }
            result
                .onSuccess { _events.send(AuthEvent.RegisterSuccess) }
                .onFailure { _events.send(AuthEvent.ShowMessage(it.message ?: "Gagal mendaftar")) }
        }
    }

    fun forgotPassword() {
        viewModelScope.launch {
            _events.send(AuthEvent.ForgotSuccess)
        }
    }
}
