package com.paras.trackit.core.network.models

import com.paras.trackit.core.network.errors.AppError

data class ErrorResponse(
    val code: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val status: String? = null,
    val appError: AppError? = null
) {
    fun toAppError(): AppError {
        return appError ?: when {
            code != null && code in 400..499 -> AppError.ClientError(
                code = code,
                message = error ?: message,
                status = status
            )

            code != null && code >= 500 -> AppError.ApiError(
                code = code,
                status = status,
                message = error ?: message
            )

            !error.isNullOrEmpty() || !message.isNullOrEmpty() -> {
                val msg = error ?: message ?: ""
                if (msg.contains("internet", ignoreCase = true) || msg.contains(
                        "connection",
                        ignoreCase = true
                    )
                ) {
                    AppError.Network.NoInternet()
                } else {
                    AppError.UnknownError(message = msg)
                }
            }

            else -> AppError.UnknownError()
        }
    }

    companion object {
        fun fromAppError(appError: AppError): ErrorResponse {
            val msg = appError.message ?: "An error occurred"
            return when (appError) {
                is AppError.Network -> ErrorResponse(
                    error = msg,
                    message = msg,
                    appError = appError
                )

                is AppError.ClientError -> ErrorResponse(
                    code = appError.code,
                    error = msg,
                    message = msg,
                    status = appError.status,
                    appError = appError
                )

                is AppError.ApiError -> ErrorResponse(
                    code = appError.code,
                    error = msg,
                    message = msg,
                    status = appError.status,
                    appError = appError
                )

                is AppError.SerializationError -> ErrorResponse(
                    error = msg,
                    message = msg,
                    appError = appError
                )

                is AppError.UnknownError -> ErrorResponse(
                    error = msg,
                    message = msg,
                    appError = appError
                )
            }
        }
    }
}
