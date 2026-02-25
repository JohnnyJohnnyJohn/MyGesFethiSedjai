package com.example.mygesfethisedjai.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EmergencyContactDto(
    val emergency_id: Long?,
    val type: String?,
    val type_details: String?,
    val firstname: String?,
    val name: String?,
    val telephone: String?,
    val mobile: String?,
    val work_phone: String?
)

@JsonClass(generateAdapter = true)
data class ProfileDto(
    val uid: Long?,
    val student_id: String?,
    val ine: String?,
    val civility: String?,
    val firstname: String?,
    val name: String?,
    val maiden_name: String?,
    val birthday: Long?,
    val birthplace: String?,
    val birth_country: String?,
    val address1: String?,
    val address2: String?,
    val city: String?,
    val zipcode: String?,
    val country: String?,
    val telephone: String?,
    val mobile: String?,
    val email: String?,
    val nationality: String?,
    val personal_mail: String?,
    val mailing: String?,
    val emergency_contact: EmergencyContactDto?,
    @Json(name = "_links") val embeddedLinks: Map<String, LinkDto>?
)
