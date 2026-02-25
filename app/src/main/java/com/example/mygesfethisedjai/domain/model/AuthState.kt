package com.example.mygesfethisedjai.domain.model

sealed class AuthState {
    data object Loading : AuthState()
    data object Unauthenticated : AuthState()
    data object Authenticated : AuthState()
}

