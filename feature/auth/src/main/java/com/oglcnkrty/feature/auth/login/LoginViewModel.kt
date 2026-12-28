package com.oglcnkrty.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AppException? = null
) {
    val canSubmit: Boolean
        get() = username.isNotBlank() && password.isNotEmpty() && !isLoading
}

class LoginViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, error = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun login() {
        val state = _uiState.value
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                userRepository.login(state.username.trim(), state.password)
                // The app reacts to the signed-in user. Clear the form for the next login.
                _uiState.value = LoginUiState()
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e) }
            }
        }
    }
}
