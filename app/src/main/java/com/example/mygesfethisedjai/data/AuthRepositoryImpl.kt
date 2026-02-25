package com.example.mygesfethisedjai.data

import android.util.Base64
import com.example.mygesfethisedjai.domain.model.AuthState
import com.example.mygesfethisedjai.domain.repository.AuthRepository
import com.example.mygesfethisedjai.storage.TokenStore
import com.example.mygesfethisedjai.utils.AppResult
import com.example.mygesfethisedjai.utils.UiText
import com.example.mygesfethisedjai.R
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

private const val AUTH_URL =
    "https://authentication.kordis.fr/oauth/authorize?response_type=token&client_id=skolae-app"

class AuthRepositoryImpl(
    private val authClient: OkHttpClient,
    private val tokenStore: TokenStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    override val authState: Flow<AuthState> =
        tokenStore.tokenFlow
            .map<String?, AuthState> { token ->
                if (token.isNullOrBlank()) {
                    AuthState.Unauthenticated
                } else {
                    AuthState.Authenticated
                }
            }
            .onStart { emit(AuthState.Loading) }

    override suspend fun login(username: String, password: String): AppResult<Unit> {
        return try {
            val response = withContext(ioDispatcher) {
                val credentials = "$username:$password"
                val encoded = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

                val request = Request.Builder()
                    .url(AUTH_URL)
                    .get()
                    .header("Authorization", "Basic $encoded")
                    .build()

                authClient.newCall(request).execute()
            }

            val code = response.code
            when {
                code == 401 || code == 403 -> {
                    Timber.w("Auth rejected with HTTP $code")
                    return AppResult.Error(
                        message = UiText.StringResource(R.string.error_auth_invalid_credentials)
                    )
                }
                code in 500..599 -> {
                    Timber.w("Server error HTTP $code")
                    return AppResult.Error(
                        message = UiText.StringResource(R.string.error_server)
                    )
                }
            }

            val location = response.header("Location")
            if (location.isNullOrBlank()) {
                Timber.w("Missing Location header on auth response, code=$code")
                return AppResult.Error(
                    message = UiText.StringResource(R.string.error_auth_invalid_credentials)
                )
            }

            if (location.contains("error=")) {
                Timber.w("OAuth error in redirect: $location")
                return AppResult.Error(
                    message = UiText.StringResource(R.string.error_auth_invalid_credentials)
                )
            }

            val accessToken = parseAccessToken(location)
            val tokenType = parseTokenType(location)

            if (accessToken == null || tokenType == null || !tokenType.equals("bearer", true)) {
                Timber.w("Unable to parse token from Location header")
                return AppResult.Error(
                    message = UiText.StringResource(R.string.error_auth_invalid_credentials)
                )
            }

            val storedToken = "Bearer $accessToken"
            tokenStore.saveToken(storedToken)

            AppResult.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: UnknownHostException) {
            Timber.w("No internet during login")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_network_unavailable)
            )
        } catch (_: SocketTimeoutException) {
            Timber.w("Timeout during login")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_timeout)
            )
        } catch (_: SSLException) {
            Timber.w("SSL error during login")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_network_generic)
            )
        } catch (t: Throwable) {
            Timber.e(t, "Auth error")
            AppResult.Error(
                message = UiText.StringResource(R.string.error_network_generic),
                cause = t
            )
        }
    }

    override suspend fun logout() {
        tokenStore.clearToken()
    }

    private fun parseAccessToken(location: String): String? {
        val regex = Regex("access_token=([^&]+)", RegexOption.IGNORE_CASE)
        val match = regex.find(location)
        return match?.groupValues?.getOrNull(1)
    }

    private fun parseTokenType(location: String): String? {
        val regex = Regex("token_type=([^&]+)", RegexOption.IGNORE_CASE)
        val match = regex.find(location)
        return match?.groupValues?.getOrNull(1)
    }
}

