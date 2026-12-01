package com.paras.trackit.presentation.appearance

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.appLanguages
import com.paras.trackit.domain.users.UpdatePreferenceUseCase
import com.paras.trackit.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppearanceViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val userPreferencesManager: UserPreferencesManager,
    private val updatePreferenceUseCase: UpdatePreferenceUseCase
) : BaseViewModel<AppearanceState, AppearanceIntent, AppearanceEffect>() {

    override fun initialState(): AppearanceState {
        return AppearanceState(
            languageBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_language)
            ),
            homeScreenBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.home_screen)
            )
        )
    }

    override suspend fun handleIntent(intent: AppearanceIntent) {
        when (intent) {
            is AppearanceIntent.LoadData -> {
                loadData()
            }

            is AppearanceIntent.OnBackButtonClicked -> {
                sendEffect(AppearanceEffect.NavigateBack)
            }

            is AppearanceIntent.SelectTheme -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.APPEARANCE_SCREEN,
                    action = "theme_selected",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = intent.theme.name
                )
                viewModelScope.launch(Dispatchers.IO) {
                    userPreferencesManager.updateTheme(intent.theme)
                    setState { copy(selectedTheme = intent.theme) }
                }
            }

            is AppearanceIntent.LanguageClicked -> {
                setState {
                    copy(
                        languageBottomSheet = currentState().languageBottomSheet.copy(
                            isShowing = true
                        )
                    )
                }
            }

            is AppearanceIntent.SelectLanguage -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.APPEARANCE_SCREEN,
                    action = "language_selected",
                    componentType = AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    componentName = intent.language
                )
                viewModelScope.launch(Dispatchers.IO) {
                    updatePreference(intent.language)
                }
            }

            is AppearanceIntent.HomeScreenClicked -> {
                setState {
                    copy(
                        homeScreenBottomSheet = currentState().homeScreenBottomSheet.copy(
                            isShowing = true
                        )
                    )
                }
            }

            is AppearanceIntent.SelectHomeScreen -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.APPEARANCE_SCREEN,
                    action = "start_destination_selected",
                    componentType = AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    componentName = intent.homeScreen
                )
                viewModelScope.launch(Dispatchers.IO) {
                    userPreferencesManager.updateStartDestination(intent.homeScreen)
                    setState {
                        copy(
                            homeScreenBottomSheet = currentState().homeScreenBottomSheet.copy(
                                isShowing = false,
                                items = currentState().homeScreenBottomSheet.items.map {
                                    it.copy(isSelected = it.id == intent.homeScreen)
                                }
                            )
                        )
                    }
                }
            }

            is AppearanceIntent.DismissBottomSheet -> {
                setState {
                    copy(
                        languageBottomSheet = currentState().languageBottomSheet.copy(
                            isShowing = false
                        ),
                        homeScreenBottomSheet = currentState().homeScreenBottomSheet.copy(
                            isShowing = false
                        )
                    )
                }
            }
        }
    }

    private fun updatePreference(
        language: String = userPreferencesManager.userPreferences.value.language,
        categoryId: String? = userPreferencesManager.userPreferences.value.categoryId.takeIf { it.isNotEmpty() },
        paymentMethodId: String? = userPreferencesManager.userPreferences.value.paymentMethodId.takeIf { it.isNotEmpty() }
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true,
                    languageBottomSheet = currentState().languageBottomSheet.copy(
                        isShowing = false
                    )
                )
            }
            when (val result = updatePreferenceUseCase(
                currency = userPreferencesManager.userPreferences.value.currency,
                timezone = userPreferencesManager.userPreferences.value.timezone,
                language = language,
                dateFormat = userPreferencesManager.userPreferences.value.dateFormat,
                defaultTransactionType = userPreferencesManager.userPreferences.value.transactionType,
                defaultCategoryId = categoryId,
                defaultPaymentMethodId = paymentMethodId
            )) {
                is Resource.Success -> {
                    userPreferencesManager.updateLanguage(language)
                    setState {
                        copy(
                            isLoadingDialog = false,
                            languageBottomSheet = currentState().languageBottomSheet.copy(
                                items = currentState().languageBottomSheet.items.map {
                                    it.copy(isSelected = it.id == language)
                                }
                            )
                        )
                    }
                    sendEffect(
                        AppearanceEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.preference_updated_successfully
                            ),
                            toastType = ToastType.Success
                        )
                    )
                }

                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        AppearanceEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.message ?: EMPTY,
                                value = R.string.failed_to_update_preference
                            ),
                            toastType = ToastType.Error
                        )
                    )
                }

                else -> {

                }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentLangCode = userPreferencesManager.userPreferences.value.language
            val currentStartDestination =
                userPreferencesManager.userPreferences.value.startDestination
                    .takeIf { it.isNotEmpty() } ?: Route.DASHBOARD.route
            setState {
                copy(
                    selectedTheme = when (userPreferencesManager.userPreferences.value.theme) {
                        ThemeOption.DARK.name -> ThemeOption.DARK
                        ThemeOption.LIGHT.name -> ThemeOption.LIGHT
                        else -> ThemeOption.SYSTEM
                    },
                    languageBottomSheet = currentState().languageBottomSheet.copy(
                        items = appLanguages.map {
                            DropDownItemModel(
                                id = it.languageCode,
                                title = it.languageName,
                                iconPlaceholderResId = R.drawable.ic_language,
                                isSelected = it.languageCode == currentLangCode
                            )
                        }
                    ),
                    homeScreenBottomSheet = currentState().homeScreenBottomSheet.copy(
                        items = listOf(
                            DropDownItemModel(
                                id = Route.DASHBOARD.route,
                                title = Route.DASHBOARD.name,
                                iconPlaceholderResId = R.drawable.ic_home_outline,
                                isSelected = currentStartDestination == Route.DASHBOARD.route
                            ),
                            DropDownItemModel(
                                id = Route.TransactionList.route,
                                title = Route.TransactionList.name,
                                iconPlaceholderResId = R.drawable.ic_home_outline,
                                isSelected = currentStartDestination == Route.TransactionList.route
                            ),
                            DropDownItemModel(
                                id = Route.Insight.route,
                                title = Route.Insight.name,
                                iconPlaceholderResId = R.drawable.ic_home_outline,
                                isSelected = currentStartDestination == Route.Insight.route
                            )
                        )
                    )
                )
            }
        }
    }
}
