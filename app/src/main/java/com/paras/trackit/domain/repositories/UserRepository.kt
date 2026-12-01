package com.paras.trackit.domain.repositories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.UserDomainModel

interface UserRepository {

    suspend fun getProfile(): Resource<UserDomainModel>

    suspend fun updatePreference(
        currency: String,
        timezone: String,
        language: String,
        dateFormat: String,
        defaultTransactionType: String,
        defaultCategoryId: String?,
        defaultPaymentMethodId: String?
    ): Resource<Unit>
}