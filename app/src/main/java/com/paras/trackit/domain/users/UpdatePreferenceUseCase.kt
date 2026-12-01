package com.paras.trackit.domain.users

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.UserRepository
import javax.inject.Inject

class UpdatePreferenceUseCase @Inject constructor(
    private val userRepository: UserRepository
) {

    suspend operator fun invoke(
        currency: String,
        timezone: String,
        language: String,
        dateFormat: String,
        defaultTransactionType: String,
        defaultCategoryId: String?,
        defaultPaymentMethodId: String?
    ): Resource<Unit> {
        return userRepository.updatePreference(
            currency, timezone, language, dateFormat,
            defaultTransactionType, defaultCategoryId, defaultPaymentMethodId
        )
    }
}