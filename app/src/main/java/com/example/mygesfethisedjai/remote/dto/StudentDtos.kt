package com.example.mygesfethisedjai.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StudentSummaryDto(
    val id: String?,
    @Json(name = "firstName") val firstName: String?,
    @Json(name = "lastName") val lastName: String?,
    val email: String?,
    val links: List<LinkDto>?,
    @Json(name = "_links") val embeddedLinks: Map<String, LinkDto>?
)

@JsonClass(generateAdapter = true)
data class StudentDetailsDto(
    val id: String?,
    @Json(name = "firstName") val firstName: String?,
    @Json(name = "lastName") val lastName: String?,
    val email: String?,
    val links: List<LinkDto>?,
    @Json(name = "_links") val embeddedLinks: Map<String, LinkDto>?
)

