package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.data.models.UpdatePreferenceRequestModel
import com.paras.trackit.data.models.UserPreferenceResponseModel
import com.paras.trackit.data.models.toUserProfileDomainModel
import com.paras.trackit.domain.models.UserDomainModel
import com.paras.trackit.domain.repositories.UserRepository
import kotlinx.coroutines.Dispatchers

class UserRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint
) : UserRepository {

    companion object {
        @Volatile
        private var instance: UserRepositoryImpl? = null

        fun getInstance(
            apiEndPoint: ApiEndPoint
        ): UserRepositoryImpl {
            return instance ?: synchronized(this) {
                instance ?: UserRepositoryImpl(apiEndPoint).also {
                    instance = it
                }
            }
        }

        @androidx.annotation.VisibleForTesting
        fun clearInstance() {
            instance = null
        }
    }

    override suspend fun getProfile(): Resource<UserDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val result = apiEndPoint.fetchUserProfile()
            if (result.success && result.data != null) {
                result.data.toUserProfileDomainModel()
            } else {
                throw Exception(result.message)
            }
        })
    }

    override suspend fun updatePreference(
        currency: String,
        timezone: String,
        language: String,
        dateFormat: String,
        defaultTransactionType: String,
        defaultCategoryId: String?,
        defaultPaymentMethodId: String?
    ): Resource<Unit> {
        return safeApiCall(Dispatchers.IO, {
            val result = apiEndPoint.updateUserProfile(
                UpdatePreferenceRequestModel(
                    preferences = UserPreferenceResponseModel(
                        currency = currency,
                        timezone = timezone,
                        language = language,
                        dateFormat = dateFormat,
                        defaultTransactionType = defaultTransactionType,
                        defaultCategoryId = defaultCategoryId,
                        defaultPaymentMethodId = defaultPaymentMethodId
                    )
                )
            )
            if (result.success.not()) {
                throw Exception(result.message)
            }
        })
    }
}