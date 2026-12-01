package com.paras.trackit.presentation.security

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SecurityViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val userPreferencesManager: UserPreferencesManager
) : BaseViewModel<SecurityState, SecurityIntent, SecurityEffect>() {

    override fun initialState(): SecurityState {
        return SecurityState(
            autoLockBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.select_auto_lock_time)
            )
        )
    }

    override suspend fun handleIntent(intent: SecurityIntent) {
        when (intent) {
            is SecurityIntent.LoadData -> {
                loadData()
            }

            is SecurityIntent.BackClicked -> {
                sendEffect(SecurityEffect.NavigateBack)
            }

            is SecurityIntent.ToggleAppLock -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.SECURITY_SCREEN,
                    action = "app_lock_toggled",
                    componentType = AnalyticsComponentType.TOGGLE,
                    componentName = intent.enabled.toString()
                )
                viewModelScope.launch(Dispatchers.IO) {
                    userPreferencesManager.updateAppLockEnabled(intent.enabled)
                    setState { copy(isAppLockEnabled = intent.enabled) }
                }
            }

            is SecurityIntent.AutoLockClicked -> {
                setState {
                    copy(
                        autoLockBottomSheet = currentState().autoLockBottomSheet.copy(
                            isShowing = true
                        )
                    )
                }
            }

            is SecurityIntent.SelectAutoLockDuration -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.SECURITY_SCREEN,
                    action = "auto_lock_duration_selected",
                    componentType = AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    componentName = intent.duration
                )
                viewModelScope.launch(Dispatchers.IO) {
                    userPreferencesManager.updateAutoLockDuration(intent.duration)
                    setState {
                        copy(
                            autoLockBottomSheet = currentState().autoLockBottomSheet.copy(
                                isShowing = false,
                                items = currentState().autoLockBottomSheet.items.map {
                                    it.copy(isSelected = it.id == intent.duration)
                                }
                            )
                        )
                    }
                }
            }

            is SecurityIntent.DismissBottomSheet -> {
                setState {
                    copy(
                        autoLockBottomSheet = currentState().autoLockBottomSheet.copy(
                            isShowing = false
                        )
                    )
                }
            }

            is SecurityIntent.TestDeviceLockClicked -> {
                sendEffect(SecurityEffect.TriggerDeviceLockPrompt)
            }

            is SecurityIntent.ChangePasswordClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.SECURITY_SCREEN,
                    action = "change_password_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "change_password_button"
                )
                sendEffect(SecurityEffect.NavigateToChangePassword)
            }
        }
    }

    private fun loadData() {
        val prefs = userPreferencesManager.userPreferences.value
        val currentAutoLock = prefs.autoLockDuration

        val durationMap = listOf(
            "0" to "Immediately",
            "1" to "After 1 minute",
            "5" to "After 5 minutes",
            "15" to "After 15 minutes",
            "30" to "After 30 minutes",
            "-1" to "Never"
        )

        setState {
            copy(
                isAppLockEnabled = prefs.isAppLockEnabled,
                autoLockBottomSheet = currentState().autoLockBottomSheet.copy(
                    items = durationMap.map { (id, title) ->
                        DropDownItemModel(
                            id = id,
                            title = title,
                            iconPlaceholderResId = R.drawable.ic_app_lock,
                            isSelected = id == currentAutoLock
                        )
                    }
                )
            )
        }
    }
}
