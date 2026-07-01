package com.caterlink.app.ui.auth

data class AuthUiState(
    val isLoading: Boolean = false
)

sealed class AuthEvent {
    data object LoginSuccess : AuthEvent()
    data object RegisterSuccess : AuthEvent()
    data object ForgotSuccess : AuthEvent()
    data class ShowMessage(val message: String) : AuthEvent()
}
