package com.example.mygesfethisedjai.network

import com.example.mygesfethisedjai.remote.DoubleOrStringAsString
import com.example.mygesfethisedjai.remote.DoubleOrStringAsStringAdapter
import com.example.mygesfethisedjai.remote.KordisApiService
import com.example.mygesfethisedjai.storage.TokenStore
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.lang.reflect.Type
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import timber.log.Timber
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

private const val AUTH_BASE_URL = "https://authentication.kordis.fr/"
private const val API_BASE_URL = "https://api.kordis.fr/"

object NetworkModule {

    fun provideAuthOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun provideApiOkHttpClient(
        tokenStore: TokenStore,
        isDebug: Boolean
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (isDebug) {
            val logging = HttpLoggingInterceptor { message ->
                Timber.tag("OkHttp").v(message)
            }.apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(logging)
        }

        return builder.build()
    }

    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(object : JsonAdapter.Factory {
                override fun create(
                    type: Type,
                    annotations: MutableSet<out Annotation>,
                    moshi: Moshi
                ): JsonAdapter<*>? {
                    if (annotations.any { it is DoubleOrStringAsString } &&
                        Types.getRawType(type) == String::class.java
                    ) {
                        return DoubleOrStringAsStringAdapter().nullSafe()
                    }
                    return null
                }
            })
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    fun provideApiRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    fun provideKordisApiService(retrofit: Retrofit): KordisApiService {
        return retrofit.create(KordisApiService::class.java)
    }
}

