package com.paras.trackit.data.models

import com.paras.trackit.domain.models.UserDomainModel
import com.paras.trackit.domain.models.UserPreferencesDomainModel


data class UserPreferenceResponseModel(
    val currency: String,
    val timezone: String,
    val language: String,
    val dateFormat: String,
    val defaultTransactionType: String,
    val defaultCategoryId: String? = null,
    val defaultPaymentMethodId: String? = null
)

data class UserProfileResponseModel(
    val id: String,
    val name: String? = null,
    val email: String,
    val emailVerified: Boolean = false,
    val avatarUrl: String? = null,
    val role: String,
    val preferences: UserPreferenceResponseModel
)

fun UserPreferenceResponseModel.toUserPreferenceDomainModel(): UserPreferencesDomainModel {
    return UserPreferencesDomainModel(
        currency = this.currency,
        timezone = this.timezone,
        language = this.language,
        dateFormat = this.dateFormat,
        defaultTransactionType = this.defaultTransactionType,
        defaultCategoryId = this.defaultCategoryId,
        defaultPaymentMethodId = this.defaultPaymentMethodId
    )
}

fun UserProfileResponseModel.toUserProfileDomainModel(): UserDomainModel {
    return UserDomainModel(
        id = this.id,
        name = this.name,
        email = this.email,
        isEmailVerified = this.emailVerified,
        role = this.role,
        avatarUrl = this.avatarUrl,
        preferences = this.preferences.toUserPreferenceDomainModel()
    )
}

data class UpdatePreferenceRequestModel(
    val preferences: UserPreferenceResponseModel
)