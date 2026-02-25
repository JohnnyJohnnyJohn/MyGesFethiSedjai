package com.example.mygesfethisedjai.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygesfethisedjai.domain.model.BannerItem
import com.example.mygesfethisedjai.domain.model.NewsItem
import com.example.mygesfethisedjai.domain.model.Profile
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeData(
    val profile: Profile,
    val banners: List<BannerItem>,
    val news: List<NewsItem>
)

class HomeViewModel(
    private val repository: MyGesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState<HomeData>(isLoading = true))
    val uiState: StateFlow<UiState<HomeData>> = _uiState

    init {
        load()
    }

    fun load() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            val profileResult = repository.getProfile()
            val bannersResult = repository.getBanners()
            val newsResult = repository.getNews()

            if (profileResult is AppResult.Success &&
                bannersResult is AppResult.Success &&
                newsResult is AppResult.Success
            ) {
                _uiState.value = UiState(
                    isLoading = false,
                    data = HomeData(
                        profile = profileResult.data,
                        banners = bannersResult.data,
                        news = newsResult.data
                    )
                )
            } else {
                val error = (profileResult as? AppResult.Error)
                    ?: (bannersResult as? AppResult.Error)
                    ?: (newsResult as? AppResult.Error)
                _uiState.value = UiState(
                    isLoading = false,
                    data = null,
                    error = error?.message
                )
            }
        }
    }

    class Factory(
        private val repository: MyGesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}

