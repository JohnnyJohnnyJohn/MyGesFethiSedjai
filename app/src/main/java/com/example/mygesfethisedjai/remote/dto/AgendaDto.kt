package com.example.mygesfethisedjai.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AgendaItemDto(
    val type: String?,
    val modality: String?,
    @Json(name = "start_date") val startDateMs: Long?,
    @Json(name = "end_date") val endDateMs: Long?,
    val name: String?,
    val rooms: List<AgendaRoomDto>?,
    val teacher: String?,
    val discipline: AgendaDisciplineDto?
)

@JsonClass(generateAdapter = true)
data class AgendaRoomDto(
    val name: String?,
    val campus: String?
)

@JsonClass(generateAdapter = true)
data class AgendaDisciplineDto(
    val trimester: String?
)

