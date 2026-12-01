package com.paras.trackit.core.network

import com.paras.trackit.R
import com.paras.trackit.core.network.errors.AppError
import com.paras.trackit.core.network.errors.ErrorFormatter
import com.paras.trackit.core.network.models.ErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorFormatterTest {

    @Test
    fun `formatTitleRes returns correct string resource for all AppError variants`() {
        assertEquals(
            R.string.net_no_internet,
            ErrorFormatter.formatTitleRes(AppError.Network.NoInternet())
        )
        assertEquals(
            R.string.error_request_timed_out,
            ErrorFormatter.formatTitleRes(AppError.Network.Timeout())
        )
        assertEquals(
            R.string.error_server_unreachable,
            ErrorFormatter.formatTitleRes(AppError.Network.ServerUnreachable())
        )

        assertEquals(
            R.string.error_session_expired,
            ErrorFormatter.formatTitleRes(AppError.ClientError(401))
        )
        assertEquals(
            R.string.error_access_denied,
            ErrorFormatter.formatTitleRes(AppError.ClientError(403))
        )
        assertEquals(
            R.string.error_resource_not_found,
            ErrorFormatter.formatTitleRes(AppError.ClientError(404))
        )
        assertEquals(
            R.string.error_too_many_requests,
            ErrorFormatter.formatTitleRes(AppError.ClientError(429))
        )
        assertEquals(
            R.string.error_client_error,
            ErrorFormatter.formatTitleRes(AppError.ClientError(400))
        )

        assertEquals(
            R.string.error_server_error,
            ErrorFormatter.formatTitleRes(AppError.ApiError(500))
        )
        assertEquals(
            R.string.error_data_error,
            ErrorFormatter.formatTitleRes(AppError.SerializationError())
        )
        assertEquals(
            R.string.error_unexpected_error,
            ErrorFormatter.formatTitleRes(AppError.UnknownError())
        )
    }

    @Test
    fun `formatUserActionHintRes returns correct string resource for all AppError variants`() {
        assertEquals(
            R.string.error_hint_check_connection,
            ErrorFormatter.formatUserActionHintRes(AppError.Network.NoInternet())
        )
        assertEquals(
            R.string.error_hint_check_signal,
            ErrorFormatter.formatUserActionHintRes(AppError.Network.Timeout())
        )
        assertEquals(
            R.string.error_hint_server_unreachable,
            ErrorFormatter.formatUserActionHintRes(AppError.Network.ServerUnreachable())
        )

        assertEquals(
            R.string.error_hint_login_again,
            ErrorFormatter.formatUserActionHintRes(AppError.ClientError(401))
        )
        assertEquals(
            R.string.error_hint_wait_moment,
            ErrorFormatter.formatUserActionHintRes(AppError.ClientError(429))
        )
        assertEquals(
            R.string.error_hint_check_inputs,
            ErrorFormatter.formatUserActionHintRes(AppError.ClientError(400))
        )

        assertEquals(
            R.string.error_hint_contact_support,
            ErrorFormatter.formatUserActionHintRes(AppError.ApiError(500))
        )
        assertEquals(
            R.string.error_hint_update_app,
            ErrorFormatter.formatUserActionHintRes(AppError.SerializationError())
        )
        assertEquals(
            R.string.error_hint_try_again,
            ErrorFormatter.formatUserActionHintRes(AppError.UnknownError())
        )
    }

    @Test
    fun `getAppError returns appError if present in ErrorResponse`() {
        val expected = AppError.Network.NoInternet()
        val response = ErrorResponse(appError = expected)
        assertEquals(expected, ErrorFormatter.getAppError(response))
    }

    @Test
    fun `getAppError maps 4xx code to ClientError`() {
        val response = ErrorResponse(code = 404, message = "Not Found")
        val result = ErrorFormatter.getAppError(response)
        assertTrue(result is AppError.ClientError)
        assertEquals(404, (result as AppError.ClientError).code)
        assertEquals("Not Found", result.message)
    }

    @Test
    fun `getAppError maps 5xx code to ApiError`() {
        val response = ErrorResponse(code = 502, error = "Bad Gateway", status = "502")
        val result = ErrorFormatter.getAppError(response)
        assertTrue(result is AppError.ApiError)
        assertEquals(502, (result as AppError.ApiError).code)
        assertEquals("Bad Gateway", result.message)
    }

    @Test
    fun `getAppError maps internet error message to NoInternet`() {
        val response = ErrorResponse(message = "No internet connection")
        val result = ErrorFormatter.getAppError(response)
        assertTrue(result is AppError.Network.NoInternet)
    }

    @Test
    fun `getAppError maps unknown message to UnknownError`() {
        val response = ErrorResponse(message = "Custom failure")
        val result = ErrorFormatter.getAppError(response)
        assertTrue(result is AppError.UnknownError)
        assertEquals("Custom failure", (result as AppError.UnknownError).message)
    }

    @Test
    fun `getAppError maps empty ErrorResponse to default UnknownError`() {
        val response = ErrorResponse()
        val result = ErrorFormatter.getAppError(response)
        assertTrue(result is AppError.UnknownError)
    }

    @Test
    fun `ErrorResponse toAppError and fromAppError helper functions work as expected`() {
        val appError = AppError.ClientError(code = 401, message = "Unauthorized", status = "401")
        val response = ErrorResponse.fromAppError(appError)

        assertEquals(401, response.code)
        assertEquals("Unauthorized", response.error)
        assertEquals(appError, response.toAppError())
    }
}
