package com.example.mygesfethisedjai.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LinkDto(
    val rel: String?,
    val href: String?
)

@JsonClass(generateAdapter = true)
data class LinksContainerDto(
    val links: List<LinkDto>?,
    @Json(name = "_links") val embedded: Map<String, LinkDto>?
)

