package com.paras.trackit.core.network.models

data class ApiResponse<T, V>(
    val success: Boolean,
    val message: String?,
    val data: T?,
    val error: ErrorResponse?,
    val meta: V?
)

data class ApiErrorResponse(
    val error: ErrorResponse?
)