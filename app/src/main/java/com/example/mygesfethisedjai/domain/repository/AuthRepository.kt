package com.example.mygesfethisedjai.domain.repository

import com.example.mygesfethisedjai.domain.model.AuthState
import com.example.mygesfethisedjai.utils.AppResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthState>

    suspend fun login(username: String, password: String): AppResult<Unit>

    suspend fun logout()
}

