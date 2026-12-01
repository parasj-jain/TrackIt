package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.data.models.UserPreferenceResponseModel
import com.paras.trackit.data.models.UserProfileResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserRepositoryImplTest {

    private val apiEndPoint: ApiEndPoint = mockk()
    private lateinit var userRepository: UserRepositoryImpl

    @Before
    fun setUp() {
        UserRepositoryImpl.clearInstance()
        userRepository = UserRepositoryImpl.getInstance(apiEndPoint)
    }

    @Test
    fun `getProfile returns success when api call succeeds`() = runTest {
        val apiResponse = ApiResponse<UserProfileResponseModel, Any>(
            success = true,
            data = UserProfileResponseModel(
                id = "u1",
                name = "Test",
                email = "test@example.com",
                emailVerified = true,
                avatarUrl = null,
                role = "USER",
                preferences = UserPreferenceResponseModel(
                    currency = "INR",
                    timezone = "UTC",
                    language = "en",
                    dateFormat = "dd/MM/yyyy",
                    defaultTransactionType = "EXPENSE"
                )
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchUserProfile() } returns apiResponse

        val result = userRepository.getProfile()
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `getProfile returns error when api call fails`() = runTest {
        val apiResponse = ApiResponse<UserProfileResponseModel, Any>(
            success = false,
            data = null,
            message = "User not found",
            error = ErrorResponse(message = "User not found"),
            meta = null
        )
        coEvery { apiEndPoint.fetchUserProfile() } returns apiResponse

        val result = userRepository.getProfile()
        assertTrue(result is Resource.Error)
    }

    @Test
    fun `updatePreference returns success when api call succeeds`() = runTest {
        val apiResponse = ApiResponse<Any, Any>(
            success = true,
            data = null,
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.updateUserProfile(any()) } returns apiResponse

        val result =
            userRepository.updatePreference("USD", "UTC", "en", "dd/MM/yyyy", "EXPENSE", null, null)
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `updatePreference returns error when api call fails`() = runTest {
        val apiResponse = ApiResponse<Any, Any>(
            success = false,
            data = null,
            message = "Update failed",
            error = ErrorResponse(message = "Update failed"),
            meta = null
        )
        coEvery { apiEndPoint.updateUserProfile(any()) } returns apiResponse

        val result =
            userRepository.updatePreference("USD", "UTC", "en", "dd/MM/yyyy", "EXPENSE", null, null)
        assertTrue(result is Resource.Error)
    }
}
