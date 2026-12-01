package com.paras.trackit.presentation.helpsupport

import com.paras.trackit.BuildConfig
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HelpSupportViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker
) : BaseViewModel<HelpSupportState, HelpSupportIntent, HelpSupportEffect>() {

    override fun initialState(): HelpSupportState = HelpSupportState()

    override suspend fun handleIntent(intent: HelpSupportIntent) {
        when (intent) {
            is HelpSupportIntent.LoadData -> {
                setState {
                    copy(
                        appVersion = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                    )
                }
            }
            is HelpSupportIntent.OnBackButtonClicked -> {
                sendEffect(HelpSupportEffect.NavigateBack)
            }

            is HelpSupportIntent.OnOptionClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.HELP_SUPPORT_SCREEN,
                    action = "help_option_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = intent.type.name
                )
                handleOptionClick(intent.type)
            }

            is HelpSupportIntent.OnPrivacyPolicyClicked -> {
                sendEffect(
                    HelpSupportEffect.ShowToast(
                        message = FormattedField(value = R.string.privacy_policy),
                        toastType = ToastType.Success,
                    )
                )
            }

            is HelpSupportIntent.OnTermsOfServiceClicked -> {
                sendEffect(
                    HelpSupportEffect.ShowToast(
                        message = FormattedField(value = R.string.terms_of_service),
                        toastType = ToastType.Success
                    )
                )
            }
        }
    }

    private fun handleOptionClick(type: HelpSupportItemType) {
        when (type) {
            HelpSupportItemType.FAQS -> {
                sendEffect(HelpSupportEffect.NavigateToFaq)
            }

            HelpSupportItemType.CONTACT_SUPPORT -> {
                sendEffect(HelpSupportEffect.OpenSupportEmail(SupportEmailType.CONTACT_SUPPORT))
            }

            HelpSupportItemType.REPORT_PROBLEM -> {
                sendEffect(HelpSupportEffect.OpenSupportEmail(SupportEmailType.REPORT_PROBLEM))
            }

            HelpSupportItemType.SUGGEST_FEATURE -> {
                sendEffect(HelpSupportEffect.OpenSupportEmail(SupportEmailType.SUGGEST_FEATURE))
            }

            HelpSupportItemType.RATE_APP -> {
                sendEffect(
                    HelpSupportEffect.NavigateToRateApp
                )
            }
        }
    }
}
