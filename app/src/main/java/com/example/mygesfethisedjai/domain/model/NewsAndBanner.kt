package com.example.mygesfethisedjai.domain.model

data class NewsItem(
    val id: String?,
    val title: String?,
    val author: String?,
    val summary: String?,
    val content: String?,
    val dateMs: Long?,
    val updateDateMs: Long?,
    val imageUrl: String?,
    val articleUrl: String?
)

data class BannerItem(
    val title: String?,
    val imageUrl: String?,
    val link: String?
)
