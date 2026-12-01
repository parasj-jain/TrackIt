package com.paras.trackit.core.network

import com.paras.trackit.R
import com.paras.trackit.core.network.errors.AppError
import com.paras.trackit.core.network.errors.ErrorFormatter
import com.paras.trackit.core.network.models.ErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppErrorTest {

    @Test
    fun `ErrorFormatter formats title resource IDs correctly`() {
        assertEquals(
            R.string.net_no_internet,
            ErrorFormatter.formatTitleRes(AppError.Network.NoInternet())
        )
        assertEquals(
            R.string.error_request_timed_out,
            ErrorFormatter.formatTitleRes(AppError.Network.Timeout())
        )
        assertEquals(
            R.string.error_session_expired,
            ErrorFormatter.formatTitleRes(AppError.ClientError(401))
        )
        assertEquals(
            R.string.error_server_error,
            ErrorFormatter.formatTitleRes(AppError.ApiError(500))
        )
        assertEquals(
            R.string.error_data_error,
            ErrorFormatter.formatTitleRes(AppError.SerializationError())
        )
    }

    @Test
    fun `ErrorFormatter formats hint resource IDs correctly`() {
        assertEquals(
            R.string.error_hint_check_connection,
            ErrorFormatter.formatUserActionHintRes(AppError.Network.NoInternet())
        )
        assertEquals(
            R.string.error_hint_login_again,
            ErrorFormatter.formatUserActionHintRes(AppError.ClientError(401))
        )
        assertEquals(
            R.string.error_hint_contact_support,
            ErrorFormatter.formatUserActionHintRes(AppError.ApiError(500))
        )
    }

    @Test
    fun `ErrorResponse toAppError converts ClientError correctly`() {
        val errorResponse = ErrorResponse(code = 400, error = "Invalid input")
        val appError = errorResponse.toAppError()
        assertTrue(appError is AppError.ClientError)
        assertEquals(400, (appError as AppError.ClientError).code)
        assertEquals("Invalid input", appError.message)
    }

    @Test
    fun `ErrorResponse toAppError converts ApiError correctly`() {
        val errorResponse = ErrorResponse(code = 503, error = "Service Unavailable")
        val appError = errorResponse.toAppError()
        assertTrue(appError is AppError.ApiError)
        assertEquals(503, (appError as AppError.ApiError).code)
        assertEquals("Service Unavailable", appError.message)
    }
}
