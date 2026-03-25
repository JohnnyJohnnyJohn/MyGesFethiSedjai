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

    @GET("/me/{year}/courses")
    suspend fun getCourses(
        @Path("year") year: String
    ): ApiEnvelopeDto<List<CourseItemDto>>
}

