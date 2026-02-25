package com.example.mygesfethisedjai.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiEnvelopeDto<T>(
    val result: T
)

