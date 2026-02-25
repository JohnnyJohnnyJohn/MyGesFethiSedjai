package com.example.mygesfethisedjai.utils

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(
        val message: UiText,
        val cause: Throwable? = null,
        val isUnauthorized: Boolean = false
    ) : AppResult<Nothing>()
}

