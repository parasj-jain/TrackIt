package com.paras.trackit.presentation.onboarding

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.LaunchNavigationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val launchNavigationManager: LaunchNavigationManager
) : BaseViewModel<OnboardingState, OnboardingIntent, OnboardingEffect>() {
    override fun initialState(): OnboardingState {
        return OnboardingState()
    }

    override suspend fun handleIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.NextPage -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.ONBOARDING_SCREEN,
                    action = "next_page_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "next_button"
                )
                if (intent.page < 2) {
                    setState {
                        copy(
                            shouldShowSkip = intent.page < 1,
                            buttonText = R.string.next.takeIf { intent.page < 1 }
                                ?: R.string.get_started,
                            currentPage = intent.page + 1
                        )
                    }
                }
                if (intent.page == 2) {
                    viewModelScope.launch(Dispatchers.IO) {
                        launchNavigationManager.setOnboardingScreenLaunched(true)
                        sendEffect(OnboardingEffect.NavigateToHome)
                    }
                }
            }
            is OnboardingIntent.Skip -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.ONBOARDING_SCREEN,
                    action = "skip_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "skip_button"
                )
                viewModelScope.launch(Dispatchers.IO) {
                    launchNavigationManager.setOnboardingScreenLaunched(true)
                    sendEffect(OnboardingEffect.NavigateToHome)
                }
            }
        }
    }
}