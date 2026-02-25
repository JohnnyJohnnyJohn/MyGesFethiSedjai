package com.example.mygesfethisedjai.domain.repository

import com.example.mygesfethisedjai.domain.model.*
import com.example.mygesfethisedjai.utils.AppResult

interface MyGesRepository {
    suspend fun getProfile(): AppResult<Profile>
    suspend fun getAgenda(startMs: Long, endMs: Long): AppResult<List<AgendaItem>>
    suspend fun getBanners(): AppResult<List<BannerItem>>
    suspend fun getNews(): AppResult<List<NewsItem>>
    suspend fun getGrades(year: String): AppResult<List<GradeItem>>
    suspend fun getAbsences(year: String): AppResult<List<AbsenceItem>>
    suspend fun getTeachers(year: String): AppResult<List<String>>
    suspend fun getClasses(year: String): AppResult<List<ClassItem>>
    suspend fun getClassStudents(classId: String): AppResult<List<StudentSummary>>
    suspend fun getStudent(studentId: String): AppResult<StudentDetails>
    suspend fun getCourses(year: String): AppResult<List<CourseItem>>
}

