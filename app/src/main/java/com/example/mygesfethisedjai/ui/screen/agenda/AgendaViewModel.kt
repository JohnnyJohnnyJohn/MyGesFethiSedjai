package com.example.mygesfethisedjai.ui.screen.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.AgendaItem
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import com.example.mygesfethisedjai.utils.date.AgendaRange
import com.example.mygesfethisedjai.utils.date.AgendaRangeCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AgendaViewModel(
    private val repository: MyGesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<List<AgendaItem>>(isLoading = true))
    val uiState: StateFlow<UiState<List<AgendaItem>>> = _uiState

    private val _loadedRange = MutableStateFlow<AgendaRange?>(null)
    val loadedRange: StateFlow<AgendaRange?> = _loadedRange

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val range = AgendaRangeCalculator.calculateRange()
            when (val result = repository.getAgenda(range.startMs, range.endMs)) {
                is AppResult.Success -> {
                    _loadedRange.value = range
                    _uiState.value = UiState(
                        isLoading = false,
                        data = result.data
                    )
                }

                is AppResult.Error -> {
                    _loadedRange.value = null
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
            return AgendaViewModel(repository) as T
        }
    }
}

