package com.paras.trackit.data.models

import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.domain.models.UserAuthDomainModel

data class RegisterResponse(
    val user: User? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

fun RegisterResponse.toRegisterResultModel(toastMessage: String): UserAuthDomainModel {
    return UserAuthDomainModel(
        id = user?.id ?: EMPTY,
        name = user?.name ?: EMPTY,
        email = user?.email ?: EMPTY,
        toastMessage = toastMessage
    )
}