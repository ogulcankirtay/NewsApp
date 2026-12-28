package com.oglcnkrty.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oglcnkrty.core.domain.repository.UserRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userRepository: UserRepository
): ViewModel() {
    fun getUser(id: String){
        viewModelScope.launch{
            userRepository.getUser(id)
        }
    }


}