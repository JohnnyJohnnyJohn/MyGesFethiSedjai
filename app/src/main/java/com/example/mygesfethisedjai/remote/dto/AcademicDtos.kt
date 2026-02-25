package com.example.mygesfethisedjai.remote.dto

import com.example.mygesfethisedjai.remote.DoubleOrStringAsString
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GradeItemDto(
    val course: String?,
    val code: String?,
    val grades: List<Double>?,
    val bonus: Double?,
    val exam: Double?,
    val average: Double?,
    val letter_mark: String?,
    val trimester: Long?,
    val trimester_name: String?,
    val year: Int?,
    @Json(name = "rc_id") val rcId: Long?,
    @DoubleOrStringAsString val ects: String?,
    @DoubleOrStringAsString val coef: String?,
    val teacher_civility: String?,
    val teacher_first_name: String?,
    val teacher_last_name: String?,
    val absences: Int?,
    val lates: Int?,
    val ccaverage: Double?,
    val links: List<LinkDto>?
)

@JsonClass(generateAdapter = true)
data class AbsenceItemDto(
    val id: String?,
    val courseName: String?,
    val date: String?,
    val justified: Boolean?
)

@JsonClass(generateAdapter = true)
data class CourseItemDto(
    val name: String?,
    val teacher: String?,
    val trimester: String?,
    val year: Int?,
    val coef: Double?,
    val ects: Double?,
    val has_documents: Boolean?,
    val has_grades: Boolean?,
    val nb_students: Int?,
    val student_group_name: String?,
    @Json(name = "rc_id") val rcId: Long?,
    val school_id: Long?,
    val student_group_id: Long?,
    val syllabus_id: Long?,
    val teacher_id: Long?,
    val trimester_id: Long?,
    val links: List<LinkDto>?
)

@JsonClass(generateAdapter = true)
data class ClassItemDto(
    val puid: String?,
    val name: String?,
    val year: String?
)

