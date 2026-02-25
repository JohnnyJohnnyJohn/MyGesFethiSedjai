package com.example.mygesfethisedjai.ui.screen.student

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.StudentDetails
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StudentDetailsViewModel(
    private val repository: MyGesRepository,
    private val studentId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<StudentDetails>(isLoading = true))
    val uiState: StateFlow<UiState<StudentDetails>> = _uiState

    init {
        load()
    }

    private fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = repository.getStudent(studentId)) {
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
                }
            }
        }
    }

    class Factory(
        private val repository: MyGesRepository,
        private val studentId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentDetailsViewModel(repository, studentId) as T
        }
    }
}

