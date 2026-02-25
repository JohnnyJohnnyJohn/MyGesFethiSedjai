package com.example.mygesfethisedjai.ui.screen.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.CourseItem
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CoursesViewModel(
    private val repository: MyGesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<List<CourseItem>>(isLoading = false))
    val uiState: StateFlow<UiState<List<CourseItem>>> = _uiState

    fun load(year: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = repository.getCourses(year)) {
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
        private val repository: MyGesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CoursesViewModel(repository) as T
        }
    }
}

