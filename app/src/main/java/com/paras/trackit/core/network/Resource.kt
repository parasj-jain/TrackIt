package com.paras.trackit.core.network

import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.ErrorResponse

/**
 * @param isLoading [Boolean]
 *
 * This sealed class is responsible for managing all states of Data
 */
sealed class Resource<T>(
    private var isLoading: Boolean = false
) {

    /**
     * @param data [T]
     *
     * This sealed class is responsible for managing Success state
     */
    class Success<T>(val data: T) : Resource<T>(false)

    /**
     * @param error [ApiResponse]
     *
     * This sealed class is responsible for managing Error state
     */
    class Error<T>(val error: ErrorResponse) : Resource<T>(false)

    /**
     * This sealed class is responsible for managing Loading state
     */
    class Loading<T> : Resource<T>(true)

}