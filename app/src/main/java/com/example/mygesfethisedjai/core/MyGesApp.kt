package com.example.mygesfethisedjai.core

import android.app.Application
import com.example.mygesfethisedjai.BuildConfig
import com.example.mygesfethisedjai.data.AuthRepositoryImpl
import com.example.mygesfethisedjai.data.MyGesRepositoryImpl
import com.example.mygesfethisedjai.domain.repository.AuthRepository
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.network.NetworkModule
import com.example.mygesfethisedjai.remote.KordisApiService
import com.example.mygesfethisedjai.storage.DataStoreTokenStore
import com.example.mygesfethisedjai.storage.TokenStore
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import timber.log.Timber

class MyGesApp : Application() {

    lateinit var tokenStore: TokenStore
        private set

    lateinit var authOkHttpClient: OkHttpClient
        private set

    lateinit var apiOkHttpClient: OkHttpClient
        private set

    lateinit var moshi: Moshi
        private set

    lateinit var retrofit: Retrofit
        private set

    lateinit var kordisApiService: KordisApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var myGesRepository: MyGesRepository
        private set

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        tokenStore = DataStoreTokenStore(applicationContext)
        authOkHttpClient = NetworkModule.provideAuthOkHttpClient()
        apiOkHttpClient = NetworkModule.provideApiOkHttpClient(
            tokenStore = tokenStore,
            isDebug = BuildConfig.DEBUG
        )
        moshi = NetworkModule.provideMoshi()
        retrofit = NetworkModule.provideApiRetrofit(
            okHttpClient = apiOkHttpClient,
            moshi = moshi
        )
        kordisApiService = NetworkModule.provideKordisApiService(retrofit)

        authRepository = AuthRepositoryImpl(
            authClient = authOkHttpClient,
            tokenStore = tokenStore
        )

        myGesRepository = MyGesRepositoryImpl(
            apiService = kordisApiService
        )
    }
}

