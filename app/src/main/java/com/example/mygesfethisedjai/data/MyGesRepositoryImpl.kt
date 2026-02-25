package com.example.mygesfethisedjai.data

import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.domain.model.*
import com.example.mygesfethisedjai.domain.repository.MyGesRepository
import com.example.mygesfethisedjai.mapper.*
import com.example.mygesfethisedjai.remote.KordisApiService
import com.example.mygesfethisedjai.utils.AppResult
import com.example.mygesfethisedjai.utils.UiText
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import retrofit2.Response
import timber.log.Timber
import java.io.IOException

class MyGesRepositoryImpl(
    private val apiService: KordisApiService
) : MyGesRepository {

    override suspend fun getProfile(): AppResult<Profile> {
        return executeRequest { apiService.getProfile().result.toDomain() }
    }

    override suspend fun getAgenda(startMs: Long, endMs: Long): AppResult<List<AgendaItem>> {
        return executeRequest {
            apiService.getAgenda(startMs, endMs).result.map { it.toDomain() }
        }
    }

    override suspend fun getBanners(): AppResult<List<BannerItem>> {
        return executeRequest {
            (apiService.getBanners().result.content ?: emptyList()).map { it.toDomain() }
        }
    }

    override suspend fun getNews(): AppResult<List<NewsItem>> {
        return executeRequest {
            (apiService.getNews().result.content ?: emptyList()).map { it.toDomain() }
        }
    }

    override suspend fun getGrades(year: String): AppResult<List<GradeItem>> {
        return executeRequest {
            val response = apiService.getGrades(year)
            if (!response.isSuccessful) throw HttpException(response)
            val body = response.body()
            (body?.result ?: emptyList()).map { it.toDomain() }
        }
    }

    override suspend fun getAbsences(year: String): AppResult<List<AbsenceItem>> {
        return executeRequest {
            apiService.getAbsences(year).result.map { it.toDomain() }
        }
    }

    override suspend fun getTeachers(year: String): AppResult<List<String>> {
        return executeRequest {
            apiService.getTeachers(year).result
        }
    }

    override suspend fun getClasses(year: String): AppResult<List<ClassItem>> {
        return executeRequest {
            apiService.getClasses(year).result.map { it.toDomain() }
        }
    }

    override suspend fun getClassStudents(classId: String): AppResult<List<StudentSummary>> {
        return executeRequest {
            apiService.getClassStudents(classId).result.map { it.toDomain() }
        }
    }

    override suspend fun getStudent(studentId: String): AppResult<StudentDetails> {
        return executeRequest {
            apiService.getStudent(studentId).result.toDomain()
        }
    }

    override suspend fun getCourses(year: String): AppResult<List<CourseItem>> {
        return executeRequest {
            apiService.getCourses(year).result.map { it.toDomain() }
        }
    }

    private suspend fun <T> executeRequest(
        block: suspend () -> T
    ): AppResult<T> {
        return try {
            val data = block()
            AppResult.Success(data)
        } catch (ce: CancellationException) {
            throw ce
        } catch (http: HttpException) {
            Timber.w(http, "HTTP error code=${http.code()}")
            if (http.code() == 401) {
                AppResult.Error(
                    message = UiText.StringResource(R.string.error_session_expired),
                    cause = http,
                    isUnauthorized = true
                )
            } else {
                AppResult.Error(
                    message = UiText.StringResource(R.string.error_network_generic),
                    cause = http
                )
            }
        } catch (io: IOException) {
            Timber.w(io, "Network IO error")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_network_unavailable),
                cause = io
            )
        } catch (t: Throwable) {
            Timber.e(t, "Unexpected error")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_network_generic),
                cause = t
            )
        }
    }
}

