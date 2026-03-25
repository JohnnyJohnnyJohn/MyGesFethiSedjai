package com.example.mygesfethisedjai.domain.repository

import com.example.mygesfethisedjai.domain.model.*
import com.example.mygesfethisedjai.utils.AppResult

interface MyGesRepository {
    suspend fun getProfile(): AppResult<Profile>
    suspend fun getAgenda(startMs: Long, endMs: Long): AppResult<List<AgendaItem>>
    suspend fun getBanners(): AppResult<List<BannerItem>>
    suspend fun getNews(): AppResult<List<NewsItem>>
    suspend fun getGrades(year: String): AppResult<List<GradeItem>>
    suspend fun getCourses(year: String): AppResult<List<CourseItem>>
}

