package com.example.mygesfethisedjai.domain.model

import java.time.ZonedDateTime

data class AgendaItem(
    val type: String?,
    val modality: String?,
    val startDate: ZonedDateTime,
    val endDate: ZonedDateTime,
    val name: String,
    val roomName: String?,
    val campus: String?,
    val teacher: String?,
    val trimester: String?
)

