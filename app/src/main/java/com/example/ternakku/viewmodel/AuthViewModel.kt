package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class AuthViewModel(private val repository: TernakRepository) : ViewModel() {

    val tokenState: StateFlow<String?> = repository.tokenFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val usernameState: StateFlow<String?> = repository.usernameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.login(email, password)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        message = response.message
                    )
                },
                onFailure = { exception ->
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        error = exception.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.trim().length < 3 || username.contains(" ")) {
            _uiState.value = AuthUiState(error = "Username minimal 3 karakter dan tanpa spasi")
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            _uiState.value = AuthUiState(error = "Format email tidak valid")
            return
        }
        if (password.length < 8) {
            _uiState.value = AuthUiState(error = "Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(username, email, password)
            result.fold(
                onSuccess = { msg ->
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        isSuccess = true,
                        message = msg
                    )
                },
                onFailure = { exception ->
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        error = exception.message ?: "Registrasi gagal"
                    )
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            resetState()
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}