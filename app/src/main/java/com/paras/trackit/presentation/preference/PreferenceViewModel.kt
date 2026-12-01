package com.paras.trackit.presentation.preference

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.appCurrencies
import com.paras.trackit.core.util.dateFormats
import com.paras.trackit.domain.budget.FetchCategoriesUseCase
import com.paras.trackit.domain.models.toDropDownItemModel
import com.paras.trackit.domain.paymentMethods.FetchPaymentMethodListUseCase
import com.paras.trackit.domain.users.FetchProfileUseCase
import com.paras.trackit.domain.users.UpdatePreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PreferenceViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val userPreferencesManager: UserPreferencesManager,
    private val formatterManager: FormatterManager,
    private val fetchProfileUseCase: FetchProfileUseCase,
    private val updatePreferenceUseCase: UpdatePreferenceUseCase,
    private val fetchCategoriesUseCase: FetchCategoriesUseCase,
    private val fetchPaymentMethodListUseCase: FetchPaymentMethodListUseCase
) : BaseViewModel<PreferenceState, PreferenceIntent, PreferenceEffect>() {
    override fun initialState(): PreferenceState {
        return PreferenceState(
            currenciesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_currency)
            ), transactionTypesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.default_transaction_type)
            ), categoriesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.select_category)
            ), dateFormatsBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_date_format)
            ), paymentMethodBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.select_payment_method)
            )
        )
    }

    override suspend fun handleIntent(intent: PreferenceIntent) {
        when (intent) {
            is PreferenceIntent.LoadData -> {
                val timeInMills = SystemClock.elapsedRealtime()
                setState {
                    copy(
                        currenciesBottomSheet = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.settings_currency),
                            items = appCurrencies.map {
                                DropDownItemModel(
                                    id = it.currency,
                                    title = "${it.currencyName} (${it.currencySymbol})",
                                    iconPlaceholderResId = 0,
                                    iconText = it.currencySymbol,
                                    isSelected = it.currency == userPreferencesManager.userPreferences.value.currency
                                )
                            }),
                        transactionTypesBottomSheet = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.default_transaction_type),
                            items = listOf(
                                DropDownItemModel(
                                    id = TransactionType.Expense.type,
                                    title = TransactionType.Expense.type.lowercase()
                                        .replaceFirstChar {
                                            if (it.isLowerCase()) it.titlecase(
                                                Locale.getDefault()
                                            ) else it.toString()
                                        },
                                    iconPlaceholderResId = R.drawable.ic_arrow_up_small,
                                    isSelected = TransactionType.Expense.type == userPreferencesManager.userPreferences.value.transactionType
                                ),
                                DropDownItemModel(
                                    id = TransactionType.Income.type,
                                    title = TransactionType.Income.type.lowercase()
                                        .replaceFirstChar {
                                            if (it.isLowerCase()) it.titlecase(
                                                Locale.getDefault()
                                            ) else it.toString()
                                        },
                                    iconPlaceholderResId = R.drawable.ic_arrow_down_small,
                                    isSelected = TransactionType.Income.type == userPreferencesManager.userPreferences.value.transactionType
                                ),
                            )
                        ),
                        categoriesBottomSheet = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.select_category),
                            items = emptyList()
                        ),
                        paymentMethodBottomSheet = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.select_payment_method),
                            items = emptyList()
                        ),
                        dateFormatsBottomSheet = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.settings_date_format),
                            items = dateFormats.map {
                                DropDownItemModel(
                                    id = it,
                                    title = formatterManager.formatDate(timeInMills, it),
                                    iconPlaceholderResId = R.drawable.ic_date,
                                    isSelected = it == userPreferencesManager.userPreferences.value.dateFormat
                                )
                            })
                    )
                }
                loadData()
            }

            is PreferenceIntent.ToggleCategoryBottomSheet -> {
                setState {
                    copy(
                        categoriesBottomSheet = currentState().categoriesBottomSheet.copy(isShowing = intent.show)
                    )
                }
            }

            is PreferenceIntent.TogglePaymentMethodBottomSheet -> {
                setState {
                    copy(
                        paymentMethodBottomSheet = currentState().paymentMethodBottomSheet.copy(
                            isShowing = intent.show
                        )
                    )
                }
            }

            is PreferenceIntent.ToggleCurrencyBottomSheet -> {
                setState {
                    copy(
                        currenciesBottomSheet = currentState().currenciesBottomSheet.copy(isShowing = intent.show)
                    )
                }
            }

            is PreferenceIntent.ToggleDateFormatBottomSheet -> {
                setState {
                    copy(
                        dateFormatsBottomSheet = currentState().dateFormatsBottomSheet.copy(
                            isShowing = intent.show
                        )
                    )
                }
            }

            is PreferenceIntent.ToggleTransactionTypeBottomSheet -> {
                setState {
                    copy(
                        transactionTypesBottomSheet = currentState().transactionTypesBottomSheet.copy(
                            isShowing = intent.show
                        )
                    )
                }
            }

            is PreferenceIntent.OnBackButtonClicked -> {
                sendEffect(PreferenceEffect.NavigateBack)
            }

            is PreferenceIntent.SelectCategory -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PREFERENCE_SCREEN,
                    "default_category_selected",
                    AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    intent.id
                )
                updatePreference(defaultCategoryId = intent.id)
            }

            is PreferenceIntent.SelectCurrency -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PREFERENCE_SCREEN,
                    "currency_selected",
                    AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    intent.id
                )
                updatePreference(currency = intent.id)
            }

            is PreferenceIntent.SelectPaymentMethod -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PREFERENCE_SCREEN,
                    "default_payment_method_selected",
                    AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    intent.id
                )
                updatePreference(defaultPaymentMethodId = intent.id)
            }

            is PreferenceIntent.SelectDateFormat -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PREFERENCE_SCREEN,
                    "date_format_selected",
                    AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    intent.id
                )
                updatePreference(dateFormat = intent.id)
            }

            is PreferenceIntent.SelectTransactionType -> {
                analyticsTracker.logScreenClicked(
                    AnalyticsScreenNames.PREFERENCE_SCREEN,
                    "default_transaction_type_selected",
                    AnalyticsComponentType.BOTTOM_SHEET_ACTION,
                    intent.id
                )
                updatePreference(
                    defaultTransactionType = intent.id
                )
            }
        }
    }

    private fun updatePreference(
        currency: String = userPreferencesManager.userPreferences.value.currency,
        defaultTransactionType: String = userPreferencesManager.userPreferences.value.transactionType,
        defaultCategoryId: String? = userPreferencesManager.userPreferences.value.categoryId.takeIf { it.isNotEmpty() },
        defaultPaymentMethodId: String? = userPreferencesManager.userPreferences.value.paymentMethodId.takeIf { it.isNotEmpty() },
        dateFormat: String = userPreferencesManager.userPreferences.value.dateFormat
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true,
                    transactionTypesBottomSheet = currentState().transactionTypesBottomSheet.copy(
                        isShowing = false
                    ),
                    categoriesBottomSheet = currentState().categoriesBottomSheet.copy(
                        isShowing = false
                    ),
                    paymentMethodBottomSheet = currentState().paymentMethodBottomSheet.copy(
                        isShowing = false
                    ),
                    currenciesBottomSheet = currentState().currenciesBottomSheet.copy(
                        isShowing = false
                    ),
                    dateFormatsBottomSheet = currentState().dateFormatsBottomSheet.copy(
                        isShowing = false
                    )
                )
            }
            when (val result = updatePreferenceUseCase(
                currency = currency,
                timezone = userPreferencesManager.userPreferences.value.timezone,
                language = userPreferencesManager.userPreferences.value.language,
                dateFormat = dateFormat,
                defaultTransactionType = defaultTransactionType,
                defaultCategoryId = defaultCategoryId,
                defaultPaymentMethodId = defaultPaymentMethodId
            )) {
                is Resource.Success -> {
                    userPreferencesManager.updateCurrency(currency)
                    userPreferencesManager.updateDateFormat(userPreferencesManager.userPreferences.value.dateFormat)
                    userPreferencesManager.updateTransactionType(userPreferencesManager.userPreferences.value.transactionType)
                    userPreferencesManager.updateCategoryId(userPreferencesManager.userPreferences.value.categoryId)
                    userPreferencesManager.updatePaymentMethodId(userPreferencesManager.userPreferences.value.paymentMethodId)
                    setState {
                        copy(
                            isLoadingDialog = false,
                            transactionTypesBottomSheet = currentState().transactionTypesBottomSheet.copy(
                                items = currentState().transactionTypesBottomSheet.items.map {
                                    it.copy(isSelected = it.id == defaultTransactionType)
                                }
                            ),
                            dateFormatsBottomSheet = currentState().dateFormatsBottomSheet.copy(
                                items = currentState().dateFormatsBottomSheet.items.map {
                                    it.copy(isSelected = it.id == dateFormat)
                                }
                            ),
                            paymentMethodBottomSheet = currentState().paymentMethodBottomSheet.copy(
                                items = currentState().paymentMethodBottomSheet.items.map {
                                    it.copy(isSelected = it.id == defaultPaymentMethodId)
                                }
                            ),
                            currenciesBottomSheet = currentState().currenciesBottomSheet.copy(
                                items = currentState().currenciesBottomSheet.items.map {
                                    it.copy(isSelected = it.id == currency)
                                }
                            ),
                            categoriesBottomSheet = currentState().categoriesBottomSheet.copy(
                                items = currentState().categoriesBottomSheet.items.map {
                                    it.copy(isSelected = it.id == defaultCategoryId)
                                }
                            )
                        )
                    }
                    sendEffect(
                        PreferenceEffect.ShowToast(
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
                        PreferenceEffect.ShowToast(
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
            setState {
                copy(
                    isLoading = true, errorMessage = null
                )
            }
            val categoriesDeferred = async { fetchCategoriesUseCase() }
            val paymentMethodsDeferred = async { fetchPaymentMethodListUseCase() }
            val profileDeferred = async { fetchProfileUseCase() }

            val categories = categoriesDeferred.await()
            val paymentMethods = paymentMethodsDeferred.await()
            val profile = profileDeferred.await()

            if (profile is Resource.Success) {
                profile.data.let {
                    userPreferencesManager.updateCurrency(it.preferences.currency)
                    userPreferencesManager.updateTimezone(it.preferences.timezone)
                    userPreferencesManager.updateLanguage(it.preferences.language)
                    userPreferencesManager.updateDateFormat(it.preferences.dateFormat)
                    userPreferencesManager.updateTransactionType(it.preferences.defaultTransactionType)
                    userPreferencesManager.updateCategoryId(
                        it.preferences.defaultCategoryId ?: EMPTY
                    )
                    userPreferencesManager.updatePaymentMethodId(
                        it.preferences.defaultPaymentMethodId ?: EMPTY
                    )
                }
                setState {
                    copy(
                        currenciesBottomSheet = currentState().currenciesBottomSheet.copy(
                            items = currentState().currenciesBottomSheet.items.map {
                                it.copy(isSelected = it.id == profile.data.preferences.currency)
                            }
                        ),
                        dateFormatsBottomSheet = currentState().dateFormatsBottomSheet.copy(
                            items = currentState().dateFormatsBottomSheet.items.map {
                                it.copy(isSelected = it.id == profile.data.preferences.dateFormat)
                            }
                        ),
                        transactionTypesBottomSheet = currentState().transactionTypesBottomSheet.copy(
                            items = currentState().transactionTypesBottomSheet.items.map {
                                it.copy(isSelected = it.id == profile.data.preferences.defaultTransactionType)
                            }
                        )
                    )
                }
            }

            if (categories is Resource.Error || paymentMethods is Resource.Error || profile is Resource.Error) {
                setState {
                    copy(
                        isLoading = false, errorMessage = FormattedField(
                            formattedValue = EMPTY, value = R.string.failed_to_load_data
                        )
                    )
                }
            } else {
                if (categories is Resource.Success) {
                    setState {
                        copy(
                            isLoading = false,
                            categoriesBottomSheet = currentState().categoriesBottomSheet.copy(
                                items = categories.data.map {
                                    it.copy(
                                        isSelected = it.id ==
                                                ((profile as Resource.Success).data.preferences.defaultCategoryId
                                                    ?: userPreferencesManager.userPreferences.value.categoryId)
                                    )
                                })
                        )
                    }
                }
                if (paymentMethods is Resource.Success) {
                    setState {
                        copy(
                            isLoading = false,
                            paymentMethodBottomSheet = currentState().paymentMethodBottomSheet.copy(
                                items = paymentMethods.data.map { it.toDropDownItemModel() }.map {
                                    it.copy(
                                        isSelected = it.id == ((profile as Resource.Success).data.preferences.defaultPaymentMethodId
                                            ?: userPreferencesManager.userPreferences.value.paymentMethodId)
                                    )
                                })
                        )
                    }
                }
            }
        }
    }
}