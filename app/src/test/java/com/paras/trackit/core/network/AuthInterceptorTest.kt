package com.paras.trackit.core.network

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GetTokenResult
import com.paras.trackit.core.managers.LogoutManager
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.APIConstants
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthInterceptorTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val logoutManager: LogoutManager = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private val chain: Interceptor.Chain = mockk()

    private lateinit var interceptor: AuthInterceptor

    @Before
    fun setUp() {
        mockkStatic(Tasks::class)
        interceptor = AuthInterceptor(firebaseAuth, logoutManager, sharedPref)
    }

    @After
    fun tearDown() {
        unmockkStatic(Tasks::class)
    }

    @Test
    fun `intercept attaches token header and returns non-401 response`() {
        val request = Request.Builder().url("https://api.example.com/test").build()
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                null
            )
        } returns "valid_token"
        every { chain.request() } returns request

        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("{}".toResponseBody())
            .build()

        every { chain.proceed(any()) } returns response

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        verify {
            chain.proceed(match {
                it.header(APIConstants.HEADER_AUTHORIZATION) == "${APIConstants.CONST_BEARER_WITH_SPACE}valid_token"
            })
        }
    }

    @Test
    fun `intercept handles 401 unauthorized and performs logout when currentUser is null`() {
        val request = Request.Builder().url("https://api.example.com/test").build()
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                null
            )
        } returns "expired_token"
        every { chain.request() } returns request
        every { firebaseAuth.currentUser } returns null

        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("{}".toResponseBody())
            .build()

        every { chain.proceed(any()) } returns response

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
        verify { logoutManager.performLogout() }
    }

    @Test
    fun `intercept handles 401 unauthorized and retries request on successful token refresh`() {
        val request = Request.Builder().url("https://api.example.com/test").build()
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                null
            )
        } returns "old_token"
        every { chain.request() } returns request

        val currentUser: FirebaseUser = mockk()
        val tokenTask: Task<GetTokenResult> = mockk()
        val tokenResult: GetTokenResult = mockk()

        every { firebaseAuth.currentUser } returns currentUser
        every { currentUser.getIdToken(true) } returns tokenTask
        every { Tasks.await(tokenTask) } returns tokenResult
        every { tokenResult.token } returns "new_token"

        val firstResponse = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("{}".toResponseBody())
            .build()

        val retryResponse = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("{}".toResponseBody())
            .build()

        every { chain.proceed(any()) } returns firstResponse andThen retryResponse

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        verify { sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, "new_token") }
    }

    @Test
    fun `intercept handles 401 unauthorized and performs logout on token refresh exception`() {
        val request = Request.Builder().url("https://api.example.com/test").build()
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                null
            )
        } returns "old_token"
        every { chain.request() } returns request

        val currentUser: FirebaseUser = mockk()
        val tokenTask: Task<GetTokenResult> = mockk()

        every { firebaseAuth.currentUser } returns currentUser
        every { currentUser.getIdToken(true) } returns tokenTask
        every { Tasks.await(tokenTask) } throws RuntimeException("Refresh failed")

        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("{}".toResponseBody())
            .build()

        every { chain.proceed(any()) } returns response

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
        verify { logoutManager.performLogout() }
    }
}
