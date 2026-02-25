package com.example.mygesfethisedjai.network

import com.example.mygesfethisedjai.storage.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        val token = runBlocking {
            tokenStore.tokenFlow.first()
        }

        val newRequest = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", token)
                .build()
        } else {
            original
        }

        return chain.proceed(newRequest)
    }
}

