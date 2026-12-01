package com.paras.trackit.presentation.profile

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.events.SessionExpiredEvent
import com.paras.trackit.core.managers.LogoutManager
import com.paras.trackit.core.util.EMPTY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val logoutManager: LogoutManager,
    private val firebaseAuth: FirebaseAuth
) : BaseViewModel<ProfileState, ProfileIntent, ProfileEffect>() {
    override fun initialState(): ProfileState {
        return ProfileState()
    }

    override suspend fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.FetchProfile -> {
                viewModelScope.launch(Dispatchers.IO) {
                    setState {
                        copy(
                            name = firebaseAuth.currentUser?.displayName ?: EMPTY,
                            email = firebaseAuth.currentUser?.email ?: EMPTY,
                            emailVerified = firebaseAuth.currentUser?.isEmailVerified ?: false,
                            profileImage = firebaseAuth.currentUser?.photoUrl?.path
                        )
                    }
                }
            }

            is ProfileIntent.PreferenceClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "preferences_clicked",
                    AnalyticsComponentType.BUTTON,
                    "preferences_button"
                )
                sendEffect(ProfileEffect.NavigateToPreference)
            }

            is ProfileIntent.CategoriesClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "categories_clicked",
                    AnalyticsComponentType.BUTTON,
                    "categories_button"
                )
                sendEffect(ProfileEffect.NavigateToCategories)
            }

            is ProfileIntent.PaymentMethodsClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "payment_methods_clicked",
                    AnalyticsComponentType.BUTTON,
                    "payment_methods_button"
                )
                sendEffect(ProfileEffect.NavigateToPaymentMethods)
            }

            is ProfileIntent.BudgetsClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "budgets_clicked",
                    AnalyticsComponentType.BUTTON,
                    "budgets_button"
                )
                sendEffect(ProfileEffect.NavigateToBudgets)
            }

            is ProfileIntent.TagsClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "tags_clicked",
                    AnalyticsComponentType.BUTTON,
                    "tags_button"
                )
                sendEffect(ProfileEffect.NavigateToTags)
            }

            is ProfileIntent.SmartFeaturesClicked -> {
                sendEffect(ProfileEffect.NavigateToSmartFeatures)
            }

            is ProfileIntent.AppearanceClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "appearance_clicked",
                    AnalyticsComponentType.BUTTON,
                    "appearance_button"
                )
                sendEffect(ProfileEffect.NavigateToAppearance)
            }

            is ProfileIntent.SecurityClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "security_clicked",
                    AnalyticsComponentType.BUTTON,
                    "security_button"
                )
                sendEffect(ProfileEffect.NavigateToSecurity)
            }

            is ProfileIntent.HelpAndSupportClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "help_support_clicked",
                    AnalyticsComponentType.BUTTON,
                    "help_support_button"
                )
                sendEffect(ProfileEffect.NavigateToHelpAndSupport)
            }

            is ProfileIntent.AboutClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "about_clicked",
                    AnalyticsComponentType.BUTTON,
                    "about_button"
                )
                sendEffect(ProfileEffect.NavigateToAbout)
            }

            is ProfileIntent.SignOutClicked -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "logout_clicked",
                    AnalyticsComponentType.BUTTON,
                    "logout_button"
                )
                setState { copy(signOutBottomSheetVisible = true) }
            }

            is ProfileIntent.LogoutCancelled -> {
                setState { copy(signOutBottomSheetVisible = false) }
            }

            is ProfileIntent.LogoutConfirmed -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PROFILE_SCREEN,
                    "logout_confirmed",
                    AnalyticsComponentType.DIALOG_BUTTON,
                    "confirm_logout_button"
                )
                viewModelScope.launch(Dispatchers.IO) {
                    setState { copy(signOutBottomSheetVisible = false) }
                    logoutManager.performLogout()
                    withContext(Dispatchers.Main) {
                        Timber.d("Emitting SessionExpiredEvent due to user logout")
                        SessionExpiredEvent.emit()
                    }
                }
            }
        }
    }

}