package com.paras.trackit.presentation.profile

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.util.EMPTY

data class ProfileState(
    val name: String = EMPTY,
    val email: String = EMPTY,
    val emailVerified: Boolean = false,
    val profileImage: String? = null,
    val signOutBottomSheetVisible: Boolean = false
) : UiState

sealed interface ProfileIntent : UiIntent {
    object FetchProfile : ProfileIntent
    object PreferenceClicked : ProfileIntent
    object CategoriesClicked : ProfileIntent
    object PaymentMethodsClicked : ProfileIntent
    object BudgetsClicked : ProfileIntent
    object TagsClicked : ProfileIntent
    object SmartFeaturesClicked : ProfileIntent
    object AppearanceClicked : ProfileIntent
    object SecurityClicked : ProfileIntent
    object HelpAndSupportClicked : ProfileIntent
    object AboutClicked : ProfileIntent
    object SignOutClicked : ProfileIntent
    object LogoutConfirmed : ProfileIntent
    object LogoutCancelled : ProfileIntent
}

sealed interface ProfileEffect : UiEffect {
    object NavigateToPreference : ProfileEffect
    object NavigateToCategories : ProfileEffect
    object NavigateToPaymentMethods : ProfileEffect
    object NavigateToBudgets : ProfileEffect
    object NavigateToTags : ProfileEffect
    object NavigateToSmartFeatures : ProfileEffect
    object NavigateToAppearance : ProfileEffect
    object NavigateToSecurity : ProfileEffect
    object NavigateToHelpAndSupport : ProfileEffect
    object NavigateToAbout : ProfileEffect
}