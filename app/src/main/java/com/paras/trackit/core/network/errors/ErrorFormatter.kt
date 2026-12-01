package com.paras.trackit.core.network.errors

import androidx.annotation.StringRes
import com.paras.trackit.R
import com.paras.trackit.core.network.models.ErrorResponse

object ErrorFormatter {

    @StringRes
    fun formatTitleRes(error: AppError): Int {
        return when (error) {
            is AppError.Network.NoInternet -> R.string.net_no_internet
            is AppError.Network.Timeout -> R.string.error_request_timed_out
            is AppError.Network.ServerUnreachable -> R.string.error_server_unreachable
            is AppError.ClientError -> when (error.code) {
                401 -> R.string.error_session_expired
                403 -> R.string.error_access_denied
                404 -> R.string.error_resource_not_found
                429 -> R.string.error_too_many_requests
                else -> R.string.error_client_error
            }

            is AppError.ApiError -> R.string.error_server_error
            is AppError.SerializationError -> R.string.error_data_error
            is AppError.UnknownError -> R.string.error_unexpected_error
        }
    }

    @StringRes
    fun formatUserActionHintRes(error: AppError): Int {
        return when (error) {
            is AppError.Network.NoInternet -> R.string.error_hint_check_connection
            is AppError.Network.Timeout -> R.string.error_hint_check_signal
            is AppError.Network.ServerUnreachable -> R.string.error_hint_server_unreachable
            is AppError.ClientError -> when (error.code) {
                401 -> R.string.error_hint_login_again
                429 -> R.string.error_hint_wait_moment
                else -> R.string.error_hint_check_inputs
            }

            is AppError.ApiError -> R.string.error_hint_contact_support
            is AppError.SerializationError -> R.string.error_hint_update_app
            is AppError.UnknownError -> R.string.error_hint_try_again
        }
    }

    fun getAppError(errorResponse: ErrorResponse): AppError {
        return errorResponse.appError ?: when {
            errorResponse.code != null && errorResponse.code in 400..499 -> {
                AppError.ClientError(
                    code = errorResponse.code,
                    message = errorResponse.error ?: errorResponse.message
                )
            }

            errorResponse.code != null && errorResponse.code >= 500 -> {
                AppError.ApiError(
                    code = errorResponse.code,
                    status = errorResponse.status,
                    message = errorResponse.error ?: errorResponse.message
                )
            }

            !errorResponse.error.isNullOrEmpty() || !errorResponse.message.isNullOrEmpty() -> {
                val msg = errorResponse.error ?: errorResponse.message ?: ""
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
}
