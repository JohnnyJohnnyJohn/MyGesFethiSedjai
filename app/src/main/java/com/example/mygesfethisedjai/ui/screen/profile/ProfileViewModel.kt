package com.example.mygesfethisedjai.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.Profile
import com.example.mygesfethisedjai.domain.repository.AuthRepository
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val myGesRepository: MyGesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<Profile>(isLoading = true))
    val uiState: StateFlow<UiState<Profile>> = _uiState

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = myGesRepository.getProfile()) {
                is AppResult.Success -> {
                    _uiState.value = UiState(
                        isLoading = false,
                        data = result.data
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = UiState(
                        isLoading = false,
                        data = null,
                        error = result.message
                    )
                    if (result.isUnauthorized) {
                        authRepository.logout()
                    }
                }
            }
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    class Factory(
        private val myGesRepository: MyGesRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(myGesRepository, authRepository) as T
        }
    }
}

