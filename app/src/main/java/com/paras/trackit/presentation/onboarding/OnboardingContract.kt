package com.paras.trackit.presentation.onboarding

import com.paras.trackit.R
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState

data class OnboardingState(
    val currentPage: Int = 0,
    val shouldShowSkip: Boolean = true,
    val buttonText: Int = R.string.next,
    val images: List<Int> = listOf(
        R.drawable.trackit_onboarding_1,
        R.drawable.trackit_onboarding_2,
        R.drawable.trackit_onboarding_3
    ),
    val titles: List<Int> = listOf(
        R.string.onboarding_title_1,
        R.string.onboarding_title_2,
        R.string.onboarding_title_3
    ),
    val descriptions: List<Int> = listOf(
        R.string.onboarding_subtitle_1,
        R.string.onboarding_subtitle_2,
        R.string.onboarding_subtitle_3
    )
) : UiState

sealed interface OnboardingIntent : UiIntent {
    data class NextPage(val page: Int) : OnboardingIntent
    object Skip : OnboardingIntent
}

sealed interface OnboardingEffect : UiEffect {
    object NavigateToHome : OnboardingEffect
}