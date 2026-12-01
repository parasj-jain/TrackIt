package com.paras.trackit.core.network

import com.google.gson.JsonSyntaxException
import com.paras.trackit.core.network.errors.AppError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SafeApiCallTest {

    @Test
    fun `safeApiCall returns Success when apiCall succeeds`() =
        runBlocking(Dispatchers.Unconfined) {
            val result = safeApiCall(Dispatchers.Unconfined, { "Success Data" })
            assertTrue(result is Resource.Success)
            assertEquals("Success Data", (result as Resource.Success).data)
        }

    @Test
    fun `safeApiCall invokes errorHandling fallback when provided on exception`() =
        runBlocking(Dispatchers.Unconfined) {
            val result = safeApiCall(
                dispatcher = Dispatchers.Unconfined,
                apiCall = { throw RuntimeException("Error") },
                errorHandling = { "Fallback Data" }
            )
            assertTrue(result is Resource.Success)
            assertEquals("Fallback Data", (result as Resource.Success).data)
        }

    @Test
    fun `safeApiCall maps UnknownHostException to NoInternet AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val result = safeApiCall<String>(Dispatchers.Unconfined, {
                throw UnknownHostException("Unable to resolve host")
            })
            assertTrue(result is Resource.Error)
            val appError = (result as Resource.Error).error.toAppError()
            assertTrue(appError is AppError.Network.NoInternet)
        }

    @Test
    fun `safeApiCall maps ConnectException and IOException to NoInternet AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val connectResult = safeApiCall<String>(Dispatchers.Unconfined, {
                throw ConnectException("Failed to connect")
            })
            assertTrue((connectResult as Resource.Error).error.toAppError() is AppError.Network.NoInternet)

            val ioResult = safeApiCall<String>(Dispatchers.Unconfined, {
                throw IOException("IO failure")
            })
            assertTrue((ioResult as Resource.Error).error.toAppError() is AppError.Network.NoInternet)
        }

    @Test
    fun `safeApiCall maps SocketTimeoutException to Timeout AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val result = safeApiCall<String>(Dispatchers.Unconfined, {
                throw SocketTimeoutException("Read timed out")
            })
            assertTrue(result is Resource.Error)
            val appError = (result as Resource.Error).error.toAppError()
            assertTrue(appError is AppError.Network.Timeout)
        }

    @Test
    fun `safeApiCall maps JsonSyntaxException to SerializationError AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val result = safeApiCall<String>(Dispatchers.Unconfined, {
                throw JsonSyntaxException("Malformed JSON")
            })
            assertTrue(result is Resource.Error)
            val appError = (result as Resource.Error).error.toAppError()
            assertTrue(appError is AppError.SerializationError)
        }

    @Test
    fun `safeApiCall maps 404 HttpException to ClientError AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val jsonError = """{"error": {"error": "Resource Not Found", "code": 404}}"""
            val body = jsonError.toResponseBody("application/json".toMediaType())
            val response = Response.error<String>(404, body)
            val result = safeApiCall<String>(Dispatchers.Unconfined, {
                throw HttpException(response)
            })
            assertTrue(result is Resource.Error)
            val appError = (result as Resource.Error).error.toAppError()
            assertTrue(appError is AppError.ClientError)
            assertEquals(404, (appError as AppError.ClientError).code)
        }

    @Test
    fun `safeApiCall maps 500 HttpException to ApiError AppError`() =
        runBlocking(Dispatchers.Unconfined) {
            val jsonError = """{"error": {"message": "Server Error", "code": 500}}"""
            val body = jsonError.toResponseBody("application/json".toMediaType())
            val response = Response.error<String>(500, body)
            val result = safeApiCall<String>(Dispatchers.Unconfined, {
                throw HttpException(response)
            })
            assertTrue(result is Resource.Error)
            val appError = (result as Resource.Error).error.toAppError()
            assertTrue(appError is AppError.ApiError)
            assertEquals(500, (appError as AppError.ApiError).code)
        }

    @Test
    fun `safeApiCall maps custom AppError and general Throwable`() =
        runBlocking(Dispatchers.Unconfined) {
            val customError = AppError.ClientError(403, "Forbidden")
            val customResult = safeApiCall<String>(Dispatchers.Unconfined, {
                throw customError
            })
            assertEquals(customError, (customResult as Resource.Error).error.toAppError())

            val unknownResult = safeApiCall<String>(Dispatchers.Unconfined, {
                throw IllegalStateException("Random state error")
            })
            assertTrue((unknownResult as Resource.Error).error.toAppError() is AppError.UnknownError)
        }
}
