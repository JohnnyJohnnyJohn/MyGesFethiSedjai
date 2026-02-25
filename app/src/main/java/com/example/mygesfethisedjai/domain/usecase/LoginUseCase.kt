package com.example.mygesfethisedjai.domain.usecase

import com.example.mygesfethisedjai.domain.repository.AuthRepository
import com.example.mygesfethisedjai.utils.AppResult

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): AppResult<Unit> {
        return authRepository.login(username, password)
    }
}

