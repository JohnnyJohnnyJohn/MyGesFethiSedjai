package com.example.mygesfethisedjai.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BannersResponseDto(
    val content: List<BannerItemDto>?
)

@JsonClass(generateAdapter = true)
data class NewsResponseDto(
    val content: List<NewsItemDto>?
)

@JsonClass(generateAdapter = true)
data class NewsItemDto(
    @Json(name = "ne_id") val neId: Long?,
    val title: String?,
    val author: String?,
    val summary: String?,
    val text: String?,
    val html: String?,
    val date: Long?,
    val update_date: Long?,
    val links: List<LinkDto>?,
    @Json(name = "_links") val embeddedLinks: Map<String, LinkDto>?
)

@JsonClass(generateAdapter = true)
data class BannerItemDto(
    val title: String?,
    val image: String?,
    val url: String?,
    val links: List<LinkDto>?
)
