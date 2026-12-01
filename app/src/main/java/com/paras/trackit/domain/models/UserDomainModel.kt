package com.paras.trackit.domain.models

data class UserPreferencesDomainModel(
    val currency: String,
    val timezone: String,
    val language: String,
    val dateFormat: String,
    val defaultTransactionType: String,
    val defaultCategoryId: String?,
    val defaultPaymentMethodId: String?
)

data class UserDomainModel(
    val id: String,
    val name: String? = null,
    val avatarUrl: String? = null,
    val email: String,
    val isEmailVerified: Boolean,
    val role: String,
    val preferences: UserPreferencesDomainModel
)