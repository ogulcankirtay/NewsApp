package com.oglcnkrty.newsapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class SessionState { LOADING, SIGNED_OUT, SIGNED_IN }

class MainViewModel(userRepository: UserRepository) : ViewModel() {
    val sessionState: StateFlow<SessionState> = userRepository.currentUser
        .map { if (it == null) SessionState.SIGNED_OUT else SessionState.SIGNED_IN }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.LOADING)
}
