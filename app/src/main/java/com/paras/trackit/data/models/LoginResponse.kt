package com.paras.trackit.data.models

import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.domain.models.UserAuthDomainModel

data class LoginResponse(
    val user: User? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

data class User(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null
)

fun LoginResponse.toUserAuthDomainModel(message: String): UserAuthDomainModel {
    return UserAuthDomainModel(
        id = this.user?.id ?: EMPTY,
        name = this.user?.name ?: EMPTY,
        email = this.user?.email ?: EMPTY,
        toastMessage = message
    )
}