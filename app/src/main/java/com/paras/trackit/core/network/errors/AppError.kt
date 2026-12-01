package com.paras.trackit.core.network.errors

sealed class AppError : Throwable() {

    sealed class Network(override val message: String? = null) : AppError() {
        class NoInternet : Network("No internet connection. Check your network and try again.")
        class Timeout : Network("Request timed out. Please try again.")
        class ServerUnreachable : Network("Server is unreachable. Please try again later.")
    }

    data class ApiError(
        val code: Int,
        val status: String? = null,
        override val message: String? = null,
        val details: List<String> = emptyList(),
        val rawError: String? = null
    ) : AppError()

    data class ClientError(
        val code: Int,
        override val message: String? = null,
        val status: String? = null
    ) : AppError()

    data class SerializationError(
        override val message: String? = "Failed to parse data received from server."
    ) : AppError()

    data class UnknownError(
        override val message: String? = "An unexpected error occurred. Please try again later.",
        val causeThrowable: Throwable? = null
    ) : AppError()
}
