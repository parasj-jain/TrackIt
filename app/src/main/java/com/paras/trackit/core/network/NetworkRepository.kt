package com.paras.trackit.core.network

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.paras.trackit.core.network.errors.AppError
import com.paras.trackit.core.network.models.ApiErrorResponse
import com.paras.trackit.core.network.models.ErrorResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher,
    apiCall: suspend () -> T,
    errorHandling: (suspend () -> T)? = null
): Resource<T> {
    return withContext(dispatcher) {
        try {
            Resource.Success(apiCall.invoke())
        } catch (throwable: Throwable) {
            Timber.e(throwable, "API call execution failed")
            if (errorHandling != null) {
                Resource.Success(errorHandling.invoke())
            } else {
                val appError = mapThrowableToAppError(throwable)
                val errorResponse = when (throwable) {
                    is HttpException -> {
                        convertErrorBody(throwable, appError)
                            ?: ErrorResponse.fromAppError(appError)
                    }

                    else -> ErrorResponse.fromAppError(appError)
                }
                Resource.Error(errorResponse)
            }
        }
    }
}

fun mapThrowableToAppError(throwable: Throwable): AppError {
    Timber.d(throwable, "Mapping throwable to AppError : ${throwable.toString()}")
    return when (throwable) {
        is UnknownHostException, is ConnectException -> AppError.Network.NoInternet()
        is SocketTimeoutException -> AppError.Network.Timeout()
        is IOException -> AppError.Network.NoInternet()
        is JsonSyntaxException -> AppError.SerializationError(
            message = "Failed to parse network response."
        )

        is HttpException -> {
            val code = throwable.code()
            val message = throwable.message()
            if (code in 400..499) {
                AppError.ClientError(code = code, message = message)
            } else if (code >= 500) {
                AppError.ApiError(code = code, message = message)
            } else {
                AppError.UnknownError(message = message, causeThrowable = throwable)
            }
        }

        is AppError -> throwable
        else -> AppError.UnknownError(
            message = throwable.localizedMessage
                ?: "An unexpected error occurred. Please try again later.",
            causeThrowable = throwable
        )
    }
}

private fun convertErrorBody(throwable: HttpException, fallbackAppError: AppError): ErrorResponse? {
    return try {
        throwable.response()?.errorBody()?.string()?.let { jsonStr ->
            val parsed = Gson().fromJson(jsonStr, ApiErrorResponse::class.java).error
            val httpCode = throwable.code()
            val derivedAppError = if (httpCode in 400..499) {
                AppError.ClientError(
                    code = httpCode,
                    message = parsed?.error ?: parsed?.message ?: throwable.message(),
                    status = parsed?.status
                )
            } else if (httpCode >= 500) {
                AppError.ApiError(
                    code = httpCode,
                    status = parsed?.status,
                    message = parsed?.error ?: parsed?.message ?: throwable.message()
                )
            } else {
                fallbackAppError
            }
            parsed?.copy(
                code = parsed.code ?: httpCode,
                appError = derivedAppError
            )
        }
    } catch (e: Exception) {
        Timber.e(e, "Error parsing HTTP error response body")
        null
    }
}
