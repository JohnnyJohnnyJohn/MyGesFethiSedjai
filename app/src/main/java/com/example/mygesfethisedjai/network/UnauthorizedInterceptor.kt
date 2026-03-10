package com.example.mygesfethisedjai.network

import com.example.mygesfethisedjai.storage.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

class UnauthorizedInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())

        if (response.code == 401) {
            Timber.w("Unauthorized (401) response detected, clearing token")
            runBlocking {
                tokenStore.clearToken()
            }
        }

        return response
    }
}
