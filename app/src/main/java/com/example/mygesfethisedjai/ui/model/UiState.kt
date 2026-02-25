package com.example.mygesfethisedjai.ui.model

import com.example.mygesfethisedjai.utils.UiText

data class UiState<T>(
    val isLoading: Boolean = false,
    val data: T? = null,
    val error: UiText? = null
)

