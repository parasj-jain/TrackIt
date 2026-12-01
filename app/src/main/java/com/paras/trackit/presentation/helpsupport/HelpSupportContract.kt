package com.paras.trackit.presentation.helpsupport

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.paras.trackit.R
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField

enum class HelpSupportItemType {
    FAQS,
    CONTACT_SUPPORT,
    REPORT_PROBLEM,
    SUGGEST_FEATURE,
    RATE_APP
}

data class HelpSupportOptionModel(
    val type: HelpSupportItemType,
    @StringRes val titleResId: Int,
    @StringRes val subtitleResId: Int,
    @DrawableRes val iconResId: Int,
)

data class HelpSupportState(
    val options: List<HelpSupportOptionModel> = listOf(
        HelpSupportOptionModel(
            type = HelpSupportItemType.FAQS,
            titleResId = R.string.faqs_title,
            subtitleResId = R.string.faqs_subtitle,
            iconResId = R.drawable.ic_help
        ),
        HelpSupportOptionModel(
            type = HelpSupportItemType.CONTACT_SUPPORT,
            titleResId = R.string.contact_support_title,
            subtitleResId = R.string.contact_support_subtitle,
            iconResId = R.drawable.ic_contact_support
        ),
        HelpSupportOptionModel(
            type = HelpSupportItemType.REPORT_PROBLEM,
            titleResId = R.string.report_problem_title,
            subtitleResId = R.string.report_problem_subtitle,
            iconResId = R.drawable.ic_report_problem
        ),
        HelpSupportOptionModel(
            type = HelpSupportItemType.SUGGEST_FEATURE,
            titleResId = R.string.suggest_feature_title,
            subtitleResId = R.string.suggest_feature_subtitle,
            iconResId = R.drawable.ic_suggest_feature
        ),
        HelpSupportOptionModel(
            type = HelpSupportItemType.RATE_APP,
            titleResId = R.string.rate_app_title,
            subtitleResId = R.string.rate_app_subtitle,
            iconResId = R.drawable.ic_rate_app
        )
    ),
    val appName: Int = R.string.app_name,
    val appTagline: Int = R.string.app_tagline,
    val appVersion: String = ""
) : UiState

sealed interface HelpSupportIntent : UiIntent {
    object LoadData : HelpSupportIntent
    object OnBackButtonClicked : HelpSupportIntent
    data class OnOptionClicked(val type: HelpSupportItemType) : HelpSupportIntent
    object OnPrivacyPolicyClicked : HelpSupportIntent
    object OnTermsOfServiceClicked : HelpSupportIntent
}

enum class SupportEmailType {
    CONTACT_SUPPORT,
    REPORT_PROBLEM,
    SUGGEST_FEATURE
}

sealed class HelpSupportEffect : UiEffect {
    object NavigateBack : HelpSupportEffect()
    object NavigateToFaq : HelpSupportEffect()

    data class OpenSupportEmail(
        val emailType: SupportEmailType
    ) : HelpSupportEffect() {
        val subject: String
            get() = when (emailType) {
                SupportEmailType.CONTACT_SUPPORT -> "TrackIt Support Request - Assistance Needed"
                SupportEmailType.REPORT_PROBLEM -> "TrackIt Bug Report - Issue Encountered"
                SupportEmailType.SUGGEST_FEATURE -> "TrackIt Feature Suggestion - New Idea / Optimization"
            }

        val body: String
            get() = when (emailType) {
                SupportEmailType.CONTACT_SUPPORT ->
                    "Hello TrackIt Support Team,\n\nI need help with the following issue:\n\n[Please describe your problem here]\n\n--- App Info ---\nApp Version: 1.0.0 (42)\nDevice: ${android.os.Build.MODEL}\nAndroid Version: ${android.os.Build.VERSION.RELEASE}\n"

                SupportEmailType.REPORT_PROBLEM ->
                    "Hello TrackIt Support Team,\n\nI encountered an issue while using the app.\n\nDescription of the problem:\n[Please describe what happened]\n\nSteps to reproduce:\n1. \n2. \n\n--- Debug Info ---\nApp Version: 1.0.0 (42)\nDevice: ${android.os.Build.MODEL}\nManufacturer: ${android.os.Build.MANUFACTURER}\nAndroid Version: ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})\nTimestamp: ${
                        java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            java.util.Locale.getDefault()
                        ).format(java.util.Date())
                    }\n"

                SupportEmailType.SUGGEST_FEATURE ->
                    "Hello TrackIt Team,\n\nI have a suggestion for a new feature or optimization in TrackIt:\n\nFeature Title / Summary:\n[Briefly name or summarize your suggestion]\n\nDescription:\n[Describe what you would like to see added or improved]\n\nWhy this would be useful / Use Case:\n[Explain how this would benefit you or other users]\n\n--- App Info ---\nApp Version: 1.0.0 (42)\nDevice: ${android.os.Build.MODEL}\nAndroid Version: ${android.os.Build.VERSION.RELEASE}\n"
            }

        val chooserTitle: String
            get() = when (emailType) {
                SupportEmailType.CONTACT_SUPPORT -> "Send Email"
                SupportEmailType.REPORT_PROBLEM -> "Send Bug Report"
                SupportEmailType.SUGGEST_FEATURE -> "Send Feature Suggestion"
            }
    }

    object NavigateToRateApp : HelpSupportEffect()
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType = ToastType.Success,
    ) : HelpSupportEffect()
}
