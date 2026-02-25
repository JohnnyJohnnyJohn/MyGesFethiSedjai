package com.example.mygesfethisedjai.ui.screen.classes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.StudentSummary
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClassStudentsViewModel(
    private val repository: MyGesRepository,
    private val classId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<List<StudentSummary>>(isLoading = true))
    val uiState: StateFlow<UiState<List<StudentSummary>>> = _uiState

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = repository.getClassStudents(classId)) {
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
        private val classId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ClassStudentsViewModel(repository, classId) as T
        }
    }
}

