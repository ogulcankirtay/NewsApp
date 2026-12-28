package com.oglcnkrty.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.common.error.AppException
import com.oglcnkrty.core.domain.model.User
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val isRefreshing: Boolean = false,
    val error: AppException? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.currentUser.collect { user -> _uiState.update { it.copy(user = user) } }
        }
        refresh()
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, error = null) }
        viewModelScope.launch {
            try {
                userRepository.refreshCurrentUser()
                _uiState.update { it.copy(isRefreshing = false) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isRefreshing = false, error = e) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { userRepository.logout() }
    }
}
