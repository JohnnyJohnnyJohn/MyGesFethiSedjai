package com.example.mygesfethisedjai.domain.model

data class EmergencyContact(
    val firstname: String?,
    val name: String?,
    val telephone: String?,
    val mobile: String?,
    val workPhone: String?
)

data class Profile(
    val uid: String,
    val studentId: String?,
    val ine: String?,
    val civility: String?,
    val firstName: String,
    val lastName: String,
    val maidenName: String?,
    val birthdayMs: Long?,
    val birthplace: String?,
    val birthCountry: String?,
    val address1: String?,
    val address2: String?,
    val city: String?,
    val zipcode: String?,
    val country: String?,
    val telephone: String?,
    val mobile: String?,
    val email: String,
    val nationality: String?,
    val personalMail: String?,
    val mailing: String?,
    val emergencyContact: EmergencyContact?,
    val photoUrl: String?
)
