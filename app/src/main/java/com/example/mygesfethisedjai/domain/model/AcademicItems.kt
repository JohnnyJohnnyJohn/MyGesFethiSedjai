package com.example.mygesfethisedjai.domain.model

data class GradeItem(
    val id: String,
    val courseName: String?,
    val teacherDisplay: String?,
    val coefficient: String?,
    val ects: String?,
    val cc1: Double?,
    val cc2: Double?,
    val exam: Double?,
    val average: Double?,
    val letterMark: String?,
    val trimesterName: String?,
    val absences: Int,
    val lates: Int,
    val ccaverage: Double?
)

data class AbsenceItem(
    val id: String,
    val courseName: String?,
    val date: String?,
    val justified: Boolean?
)

data class CourseItem(
    val id: String,
    val name: String?,
    val teacherName: String?,
    val trimester: String?,
    val year: Int?,
    val coef: Double,
    val ects: Double,
    val hasDocuments: Boolean,
    val hasGrades: Boolean,
    val nbStudents: Int,
    val studentGroupName: String?,
    val rcId: Long?
)

data class ClassItem(
    val puid: String,
    val name: String?,
    val year: String?
)

