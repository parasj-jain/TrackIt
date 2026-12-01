package com.paras.trackit.presentation.splash

import androidx.lifecycle.viewModelScope
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.domain.users.FetchProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchProfileUseCase: FetchProfileUseCase,
    private val launchNavigationManager: LaunchNavigationManager,
    private val userPreferencesManager: UserPreferencesManager
) : BaseViewModel<SplashState, SplashIntent, SplashEffect>() {

    override fun initialState(): SplashState {
        return SplashState(data = null)
    }

    override suspend fun handleIntent(intent: SplashIntent) {
        when (intent) {
            is SplashIntent.LoadData -> {
                viewModelScope.launch(Dispatchers.IO) {
                    fetchProfile()
                    sendEffect(SplashEffect.Navigate(launchNavigationManager.getInitialScreenRoute()))
                }
            }
        }
    }

    private suspend fun fetchProfile() {
        if (!launchNavigationManager.isUserLoggedIn()) {
            return
        }
        when (val result = fetchProfileUseCase()) {
            is Resource.Success -> {
                userPreferencesManager.updateName(result.data.name ?: EMPTY)
                userPreferencesManager.updateProfilePic(result.data.avatarUrl ?: EMPTY)
                userPreferencesManager.updateEmail(result.data.email)
                userPreferencesManager.updateEmailVerified(result.data.isEmailVerified)
                userPreferencesManager.updateCurrency(result.data.preferences.currency)
                userPreferencesManager.updateTimezone(result.data.preferences.timezone)
                userPreferencesManager.updateLanguage(result.data.preferences.language)
                userPreferencesManager.updateDateFormat(result.data.preferences.dateFormat)
                userPreferencesManager.updateTransactionType(result.data.preferences.defaultTransactionType)
                userPreferencesManager.updateCategoryId(
                    result.data.preferences.defaultCategoryId ?: EMPTY
                )
                userPreferencesManager.updatePaymentMethodId(
                    result.data.preferences.defaultPaymentMethodId ?: EMPTY
                )
            }

            else -> {

            }
        }
    }
}