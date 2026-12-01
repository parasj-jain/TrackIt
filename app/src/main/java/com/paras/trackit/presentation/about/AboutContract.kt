package com.paras.trackit.presentation.about

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.paras.trackit.R
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField

enum class AboutItemType {
    WEBSITE,
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    SHARE_APP,
    RATE_APP
}

data class AboutOptionModel(
    val type: AboutItemType,
    @StringRes val titleResId: Int,
    @StringRes val subtitleResId: Int,
    @DrawableRes val iconResId: Int,
)

data class AboutState(
    val options: List<AboutOptionModel> = listOf(
        AboutOptionModel(
            type = AboutItemType.WEBSITE,
            titleResId = R.string.about_visit_website,
            subtitleResId = R.string.about_visit_website_subtitle,
            iconResId = R.drawable.ic_info
        ),
        AboutOptionModel(
            type = AboutItemType.PRIVACY_POLICY,
            titleResId = R.string.privacy_policy,
            subtitleResId = R.string.about_privacy_policy_subtitle,
            iconResId = R.drawable.ic_security
        ),
        AboutOptionModel(
            type = AboutItemType.TERMS_OF_SERVICE,
            titleResId = R.string.terms_of_service,
            subtitleResId = R.string.about_terms_of_service_subtitle,
            iconResId = R.drawable.ic_help
        ),
        AboutOptionModel(
            type = AboutItemType.SHARE_APP,
            titleResId = R.string.about_share_app,
            subtitleResId = R.string.about_share_app_subtitle,
            iconResId = R.drawable.ic_send
        ),
        AboutOptionModel(
            type = AboutItemType.RATE_APP,
            titleResId = R.string.rate_app_title,
            subtitleResId = R.string.rate_app_subtitle,
            iconResId = R.drawable.ic_rate_app
        )
    ),
    val appName: Int = R.string.app_name,
    val appTagline: Int = R.string.app_tagline,
    val appVersion: String = EMPTY,
    @StringRes val appDescription: Int = R.string.about_overview_content
) : UiState

sealed interface AboutIntent : UiIntent {
    object OnBackButtonClicked : AboutIntent
    object LoadData : AboutIntent
    data class OnOptionClicked(val type: AboutItemType) : AboutIntent
}

sealed class AboutEffect : UiEffect {
    object NavigateBack : AboutEffect()
    object OpenWebsite : AboutEffect()
    object OpenPrivacyPolicy : AboutEffect()
    object OpenTermsOfService : AboutEffect()
    object ShareApp : AboutEffect()
    object RateApp : AboutEffect()
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType = ToastType.Success,
    ) : AboutEffect()
}
