package com.paras.trackit.core.network

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.events.SessionExpiredEvent
import com.paras.trackit.core.managers.LogoutManager
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.APIConstants
import com.paras.trackit.core.util.SharedPrefConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import okio.withLock
import timber.log.Timber
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

/**
 * Interceptor that handles authentication by:
 * 1. Adding access token to every request
 * 2. Catching 401 (Unauthorized) responses
 * 3. Attempting to refresh the token synchronously
 * 4. Retrying the original request with the new token
 * 5. Clearing tokens and failing if refresh is unsuccessful
 */
class AuthInterceptor @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val logoutManager: LogoutManager,
    private val sharedPref: SharedPref
) : Interceptor {

    private val lock = ReentrantLock()

    @Volatile
    private var isRefreshing = false

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()

        // Add access token to the request header
        val accessToken = sharedPref.getString(SharedPrefConstants.KEY_ACCESS_TOKEN, null)
        if (!accessToken.isNullOrEmpty()) {
            Timber.d("Attaching authorization token to request: %s", request.url)
            request = request.newBuilder()
                .header(
                    APIConstants.HEADER_AUTHORIZATION,
                    "${APIConstants.CONST_BEARER_WITH_SPACE}$accessToken"
                )
                .build()
        }
        // Make the original request
        val response = chain.proceed(request)

        // If not 401 → return normally
        if (response.code != 401) return response

        Timber.w(
            "Received 401 Unauthorized for request: %s. Attempting token refresh.",
            request.url
        )

        lock.withLock {
            val currentToken = sharedPref.getString(SharedPrefConstants.KEY_ACCESS_TOKEN, null)
            // Check if another thread already refreshed the token while we were waiting for the lock
            if (!currentToken.isNullOrEmpty() && currentToken != accessToken) {
                Timber.d("Token was already refreshed by another thread")
            } else {
                if (!isRefreshing) {
                    isRefreshing = true
                    try {
                        val currentUser = firebaseAuth.currentUser
                        if (currentUser == null) {
                            Timber.e("No Firebase user found. Token refresh failed. Logging user out.")
                            handleLogout()
                        } else {
                            Timber.d("Refreshing Firebase ID token synchronously...")
                            val task = currentUser.getIdToken(true)
                            val tokenResult = Tasks.await(task)
                            val newToken = tokenResult.token

                            if (!newToken.isNullOrEmpty()) {
                                sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, newToken)
                            } else {
                                Timber.e("Refreshed ID token is null or empty. Logging user out.")
                                handleLogout()
                            }
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to refresh ID token. Logging user out.")
                        handleLogout()
                    } finally {
                        isRefreshing = false
                    }
                }
            }
        }

        // Retry original request with updated token if available
        val newAccessToken = sharedPref.getString(SharedPrefConstants.KEY_ACCESS_TOKEN, null)
        if (newAccessToken.isNullOrEmpty()) {
            return response
        }

        // Close the original 401 response before retrying
        response.close()

        val newRequest = request.newBuilder()
            .removeHeader(APIConstants.HEADER_AUTHORIZATION)
            .addHeader(APIConstants.HEADER_AUTHORIZATION, "${APIConstants.CONST_BEARER_WITH_SPACE}$newAccessToken")
            .build()

        return chain.proceed(newRequest)
    }

    private fun handleLogout() {
        logoutManager.performLogout()
        CoroutineScope(Dispatchers.Main).launch {
            Timber.d("Emitting SessionExpiredEvent due to authorization failure")
            SessionExpiredEvent.emit()
        }
    }
}
