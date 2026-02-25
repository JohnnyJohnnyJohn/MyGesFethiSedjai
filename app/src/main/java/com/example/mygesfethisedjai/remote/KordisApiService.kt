package com.example.mygesfethisedjai.remote

import com.example.mygesfethisedjai.remote.dto.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface KordisApiService {

    @GET("/me/profile")
    suspend fun getProfile(): ApiEnvelopeDto<ProfileDto>

    @GET("/me/agenda")
    suspend fun getAgenda(
        @Query("start") startMs: Long,
        @Query("end") endMs: Long
    ): ApiEnvelopeDto<List<AgendaItemDto>>

    @GET("/me/news/banners")
    suspend fun getBanners(): ApiEnvelopeDto<BannersResponseDto>

    @GET("/me/news")
    suspend fun getNews(): ApiEnvelopeDto<NewsResponseDto>

    @GET("/me/{year}/grades")
    suspend fun getGrades(
        @Path("year") year: String
    ): Response<ApiEnvelopeDto<List<GradeItemDto>>>

    @GET("/me/{year}/absences")
    suspend fun getAbsences(
        @Path("year") year: String
    ): ApiEnvelopeDto<List<AbsenceItemDto>>

    @GET("/me/{year}/teachers")
    suspend fun getTeachers(
        @Path("year") year: String
    ): ApiEnvelopeDto<List<String>>

    @GET("/me/{year}/classes")
    suspend fun getClasses(
        @Path("year") year: String
    ): ApiEnvelopeDto<List<ClassItemDto>>

    @GET("/me/classes/{classId}/students")
    suspend fun getClassStudents(
        @Path("classId") classId: String
    ): ApiEnvelopeDto<List<StudentSummaryDto>>

    @GET("/me/students/{studentId}")
    suspend fun getStudent(
        @Path("studentId") studentId: String
    ): ApiEnvelopeDto<StudentDetailsDto>

    @GET("/me/{year}/courses")
    suspend fun getCourses(
        @Path("year") year: String
    ): ApiEnvelopeDto<List<CourseItemDto>>
}

