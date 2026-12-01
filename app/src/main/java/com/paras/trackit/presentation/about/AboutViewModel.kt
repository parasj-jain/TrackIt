package com.paras.trackit.presentation.about

import com.paras.trackit.BuildConfig
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AboutViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker
) : BaseViewModel<AboutState, AboutIntent, AboutEffect>() {

    override fun initialState(): AboutState = AboutState()

    override suspend fun handleIntent(intent: AboutIntent) {
        when (intent) {
            is AboutIntent.LoadData -> {
                setState {
                    copy(
                        appVersion = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                    )
                }
            }

            is AboutIntent.OnBackButtonClicked -> {
                sendEffect(AboutEffect.NavigateBack)
            }

            is AboutIntent.OnOptionClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.ABOUT_SCREEN,
                    action = "about_option_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = intent.type.name
                )
                handleOptionClick(intent.type)
            }
        }
    }

    private fun handleOptionClick(type: AboutItemType) {
        when (type) {
            AboutItemType.WEBSITE -> {
                sendEffect(AboutEffect.OpenWebsite)
            }

            AboutItemType.PRIVACY_POLICY -> {
                sendEffect(AboutEffect.OpenPrivacyPolicy)
            }

            AboutItemType.TERMS_OF_SERVICE -> {
                sendEffect(AboutEffect.OpenTermsOfService)
            }

            AboutItemType.SHARE_APP -> {
                sendEffect(AboutEffect.ShareApp)
            }

            AboutItemType.RATE_APP -> {
                sendEffect(AboutEffect.RateApp)
            }
        }
    }
}
