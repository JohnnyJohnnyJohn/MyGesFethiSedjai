package com.example.mygesfethisedjai.domain.usecase

import com.example.mygesfethisedjai.domain.model.AuthState
import com.example.mygesfethisedjai.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveAuthStateUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<AuthState> = authRepository.authState
}

