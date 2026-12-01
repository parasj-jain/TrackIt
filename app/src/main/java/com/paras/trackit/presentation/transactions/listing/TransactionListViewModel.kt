package com.paras.trackit.presentation.transactions.listing

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.AmountFilterModel
import com.paras.trackit.domain.models.DateFilterModel
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.domain.transaction.LoadTransactionFilterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionListViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchAllTransaction: FetchAllTransactionsUseCase,
    private val loadTransactionFilterUseCase: LoadTransactionFilterUseCase,
    private val formatterManager: FormatterManager,
    private val userPreferencesManager: UserPreferencesManager
) : BaseViewModel<TransactionListState, TransactionListIntent, TransactionListEffect>() {

    init {
        viewModelScope.launch {
            userPreferencesManager.userPreferences
                .drop(1)
                .collect {
                    loadFilters()
                }
        }
    }

    override fun initialState(): TransactionListState {
        return TransactionListState(
            isFilterShowing = false,
            transactions = emptyList(),
            filterState = FilterState(
                dateFilter = DateFilterState(
                    from = FormattedField(
                        formattedValue = EMPTY,
                        value = 0
                    ),
                    to = FormattedField(
                        formattedValue = EMPTY,
                        value = 0
                    ),
                ),
                amountFilter = AmountFilterState(
                    minAmount = FormattedField(EMPTY, null),
                    maxAmount = FormattedField(EMPTY, null)
                ),
                typeFilter = null,
                paymentMethodFilter = CategoryPaymentMethodFilterState(
                    false,
                    emptyList()
                ),
                categoryFilter = CategoryPaymentMethodFilterState(
                    false,
                    emptyList()
                ),
                tagsFilter = CategoryPaymentMethodFilterState(
                    false,
                    emptyList()
                )
            ),
            appliedFilterDomainModel = null,
            isError = false,
            errorMessage = null,
            groupedTransaction = emptyMap()
        )
    }

    override suspend fun handleIntent(intent: TransactionListIntent) {
        when (intent) {
            is TransactionListIntent.LoadData -> {
                // Load Filters
                setState { copy(isLoading = false) }
                loadFilters()
            }

            is TransactionListIntent.Refresh -> {
                setState { copy(isRefreshing = true) }
                loadFilters()
            }

            is TransactionListIntent.BackClicked -> {
                sendEffect(TransactionListEffect.NavigateToBack)
            }

            is TransactionListIntent.ToggleSearch -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_LIST_SCREEN,
                    action = "search_toggled",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "search_icon"
                )
                val newVisible = !currentState().isSearchVisible
                setState {
                    copy(
                        isSearchVisible = newVisible,
                        searchQuery = if (!newVisible) "" else searchQuery
                    )
                }
            }

            is TransactionListIntent.OnSearchQueryChanged -> {
                setState { copy(searchQuery = intent.query) }
            }

            is TransactionListIntent.ClearSearchQuery -> {
                setState { copy(searchQuery = "") }
            }

            is TransactionListIntent.TransactionClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_LIST_SCREEN,
                    action = "transaction_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.transactionId
                )
                sendEffect(TransactionListEffect.NavigateToTransactionDetail(intent.transactionId))
            }

            is TransactionListIntent.FilterClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_LIST_SCREEN,
                    action = "filter_toggled",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "filter_icon"
                )
                setState { copy(isFilterShowing = true) }
            }

            is TransactionListIntent.ClearFilterClicked -> {
                currentState().appliedFilterDomainModel?.let { filterDomainModel ->
                    setState {
                        copy(
                            filterState = filterDomainModel.toFilterState()
                        )
                    }
                }
            }

            is TransactionListIntent.CloseFilterView -> {
                setState { copy(isFilterShowing = false) }
            }

            is TransactionListIntent.OnFromDateClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            dateFilter = currentState().filterState.dateFilter.copy(
                                isFromDatePopupVisible = true,
                                isToDatePopupVisible = false
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnToDateClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            dateFilter = currentState().filterState.dateFilter.copy(
                                isFromDatePopupVisible = false,
                                isToDatePopupVisible = true
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnDateFilterApplied -> {
                val from =
                    intent.timestamp.takeIf { currentState().filterState.dateFilter.isFromDatePopupVisible }
                        ?: currentState().filterState.dateFilter.from.value
                val to =
                    intent.timestamp.takeIf { currentState().filterState.dateFilter.isToDatePopupVisible }
                        ?: currentState().filterState.dateFilter.to.value
                val isInvalid = from > 0 && to > 0 && from > to
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            dateFilter = currentState().filterState.dateFilter.copy(
                                from = FormattedField(
                                    formattedValue = formatterManager.formatDate(from)
                                        .takeIf { from > 0 }
                                        ?: EMPTY,
                                    value = from
                                ),
                                to = FormattedField(
                                    formattedValue = formatterManager.formatDate(to)
                                        .takeIf { to > 0 }
                                        ?: EMPTY,
                                    value = to
                                ),
                                errorResId = R.string.error_filter_date_invalid.takeIf { isInvalid }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnAmountFilterApplied -> {
                val min = intent.min
                val max = intent.max
                val isInvalid = min != null && max != null && min > max
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            amountFilter = currentState().filterState.amountFilter.copy(
                                minAmount = FormattedField(
                                    formattedValue = min?.let { formatterManager.formatAmount(it) }
                                        ?: EMPTY,
                                    value = min
                                ),
                                maxAmount = FormattedField(
                                    formattedValue = max?.let { formatterManager.formatAmount(it) }
                                        ?: EMPTY,
                                    value = max
                                ),
                                errorResId = R.string.error_filter_amount_invalid.takeIf { isInvalid }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnTypeFilterApplied -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            typeFilter = intent.selectedType,
                            categoryFilter = currentState().filterState.categoryFilter.copy(
                                options = currentState().filterState.categoryFilter.options.map {
                                    if (intent.selectedType != null) {
                                        it.copy(isSelected = false)
                                    } else {
                                        it
                                    }
                                }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnCategoryFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            categoryFilter = currentState().filterState.categoryFilter.copy(
                                isBottomSheetVisible = false,
                                options = currentState().filterState.categoryFilter.options.map { option ->
                                    option.copy(
                                        isSelected = false.takeIf { (intent.itemId != option.id) }
                                            ?: option.isSelected.not()
                                    )
                                }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnTagFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            tagsFilter = currentState().filterState.tagsFilter.copy(
                                options = currentState().filterState.tagsFilter.options.map { option ->
                                    option.copy(
                                        isSelected = (!option.isSelected)
                                            .takeIf { intent.itemId == option.id }
                                            ?: option.isSelected
                                    )
                                }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.OnPaymentMethodFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            paymentMethodFilter = currentState().filterState.paymentMethodFilter.copy(
                                isBottomSheetVisible = false,
                                options = currentState().filterState.paymentMethodFilter.options.map { option ->
                                    option.copy(
                                        isSelected = false.takeIf { (intent.itemId != option.id) }
                                            ?: option.isSelected.not()
                                    )
                                }
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.DismissDatePicker -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            dateFilter = currentState().filterState.dateFilter.copy(
                                isFromDatePopupVisible = false,
                                isToDatePopupVisible = false
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.ShowFilterView -> {
                setState { copy(isFilterShowing = true) }
            }

            is TransactionListIntent.CategoryFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            categoryFilter = currentState().filterState.categoryFilter.copy(
                                isBottomSheetVisible = true
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.PaymentMethodFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            paymentMethodFilter = currentState().filterState.paymentMethodFilter.copy(
                                isBottomSheetVisible = true
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.TagsFilterClicked -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            tagsFilter = currentState().filterState.tagsFilter.copy(
                                isBottomSheetVisible = true
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.DismissFilterBottomSheet -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            categoryFilter = currentState().filterState.categoryFilter.copy(
                                isBottomSheetVisible = false
                            ),
                            paymentMethodFilter = currentState().filterState.paymentMethodFilter.copy(
                                isBottomSheetVisible = false
                            ),
                            tagsFilter = currentState().filterState.tagsFilter.copy(
                                isBottomSheetVisible = false
                            )
                        )
                    )
                }
            }

            is TransactionListIntent.ApplyFilter -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_LIST_SCREEN,
                    action = "filter_applied",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "apply_filter_button"
                )
                val isValid = currentState().filterState.dateFilter.errorResId == null &&
                        currentState().filterState.amountFilter.errorResId == null
                if (!isValid) {
//                    sendEffect(TransactionListEffect.ShowToast("Invalid filter data. Please check your inputs."))
                    return
                }
                setState {
                    copy(
                        isFilterShowing = false,
                        appliedFilterDomainModel = FilterDomainModel(
                            dateFilter = DateFilterModel(
                                from = currentState().filterState.dateFilter.from.value.takeIf { it > 0 },
                                to = currentState().filterState.dateFilter.to.value.takeIf { it > 0 }
                            ),
                            amountFilter = AmountFilterModel(
                                minAmount = currentState().filterState.amountFilter.minAmount?.value
                                    ?.takeIf { it > 0.0 },
                                maxAmount = currentState().filterState.amountFilter.maxAmount?.value
                                    ?.takeIf { it > 0.0 }
                            ),
                            typeFilter = currentState().filterState.typeFilter,
                            categoryFilter = currentState().filterState.categoryFilter.options,
                            paymentMethodFilter = currentState().filterState.paymentMethodFilter.options,
                            tags = currentState().filterState.tagsFilter.options
                        )
                    )
                }
            }

            is TransactionListIntent.ClearDateFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            dateFilter = currentState().filterState.dateFilter.copy(
                                from = FormattedField("Select from", 0),
                                to = FormattedField("Select to", 0),
                                errorResId = null
                            )
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            dateFilter = DateFilterModel().takeIf { intent.clearApplied }
                                ?: (currentState().appliedFilterDomainModel?.dateFilter
                                    ?: DateFilterModel())
                        )
                    )
                }
            }

            is TransactionListIntent.ClearAmountFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            amountFilter = currentState().filterState.amountFilter.copy(
                                minAmount = null,
                                maxAmount = null,
                                errorResId = null
                            )
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            amountFilter = AmountFilterModel().takeIf { intent.clearApplied }
                                ?: (currentState().appliedFilterDomainModel?.amountFilter
                                    ?: AmountFilterModel())
                        )
                    )
                }
            }

            is TransactionListIntent.ClearTypeFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            typeFilter = null
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            typeFilter = if (intent.clearApplied) null else currentState().appliedFilterDomainModel?.typeFilter
                        )
                    )
                }
            }

            is TransactionListIntent.ClearCategoryFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            categoryFilter = currentState().filterState.categoryFilter.copy(
                                options = currentState().filterState.categoryFilter.options.map { option ->
                                    option.copy(isSelected = false)
                                }
                            )
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            categoryFilter = currentState().appliedFilterDomainModel?.categoryFilter?.map { option ->
                                option.copy(isSelected = false)
                            }.takeIf { intent.clearApplied }
                                ?: (currentState().appliedFilterDomainModel?.categoryFilter
                                    ?: emptyList())
                        )
                    )
                }
            }

            is TransactionListIntent.ClearPaymentMethodFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            paymentMethodFilter = currentState().filterState.paymentMethodFilter.copy(
                                options = currentState().filterState.paymentMethodFilter.options.map { option ->
                                    option.copy(isSelected = false)
                                }
                            )
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            paymentMethodFilter = currentState().appliedFilterDomainModel?.paymentMethodFilter?.map { option ->
                                option.copy(isSelected = false)
                            }.takeIf { intent.clearApplied }
                                ?: (currentState().appliedFilterDomainModel?.paymentMethodFilter
                                    ?: emptyList())
                        )
                    )
                }
            }

            is TransactionListIntent.ClearTagsFilter -> {
                setState {
                    copy(
                        filterState = currentState().filterState.copy(
                            tagsFilter = currentState().filterState.tagsFilter.copy(
                                options = currentState().filterState.tagsFilter.options.map { option ->
                                    option.copy(isSelected = false)
                                }
                            )
                        ),
                        appliedFilterDomainModel = currentState().appliedFilterDomainModel?.copy(
                            tags = currentState().appliedFilterDomainModel?.tags?.map { option ->
                                option.copy(isSelected = false)
                            }.takeIf { intent.clearApplied }
                                ?: (currentState().appliedFilterDomainModel?.tags
                                    ?: emptyList())
                        )
                    )
                }
            }

            is TransactionListIntent.ClearAllFilters -> {
                setState {
                    copy(
                        filterState = currentState().appliedFilterDomainModel?.toFilterState()
                            ?: getDefaultFilterState()
                    )
                }
            }

            is TransactionListIntent.SetRefreshing -> {
                setState { copy(isRefreshing = intent.isRefreshing) }
            }

            is TransactionListIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChanges) }
            }
        }
    }

    private fun loadFilters() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = loadTransactionFilterUseCase()) {
                is Resource.Success -> {
                    result.data?.let {
                        setState {
                            copy(
                                filterState = it.toFilterState(),
                                appliedFilterDomainModel = result.data
                            )
                        }
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isError = true,
                            errorMessage = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.error_loading_transactions_subtitle
                            )
                        )
                    }
                }

                else -> {}
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val transactionsFlow: Flow<PagingData<TransactionDomainModel>> = state
        .map { Pair(it.appliedFilterDomainModel, it.searchQuery) }
        .distinctUntilChanged()
        .debounce(300L)
        .flatMapLatest { (filterState, query) ->
            fetchAllTransaction(
                from = filterState?.dateFilter?.from,
                to = filterState?.dateFilter?.to,
                minAmount = filterState?.amountFilter?.minAmount,
                maxAmount = filterState?.amountFilter?.maxAmount,
                type = filterState?.typeFilter,
                categories = filterState?.categoryFilter?.filter { it.isSelected }
                    ?.map { it.id } ?: emptyList(),
                paymentMethods = filterState?.paymentMethodFilter?.filter { it.isSelected }
                    ?.map { it.id } ?: emptyList(),
                tags = filterState?.tags?.filter { it.isSelected }
                    ?.map { it.id } ?: emptyList(),
                query = query.takeIf { it.isNotBlank() }
            ).cachedIn(viewModelScope)
        }

    private fun FilterDomainModel.toFilterState(): FilterState {
        return FilterState(
            isDatePopupVisible = false,
            dateFilter = DateFilterState(
                isFromDatePopupVisible = false,
                isToDatePopupVisible = false,
                from = FormattedField(
                    formattedValue = this.dateFilter.from?.let { formatterManager.formatDate(it) }
                        ?: EMPTY,
                    value = this.dateFilter.from ?: 0
                ),
                to = FormattedField(
                    formattedValue = this.dateFilter.to?.let { formatterManager.formatDate(it) }
                        ?: EMPTY,
                    value = this.dateFilter.to ?: 0
                ),
                errorResId = null
            ),
            amountFilter = AmountFilterState(
                minAmount = FormattedField(
                    formattedValue = this.amountFilter.minAmount?.let {
                        formatterManager.formatAmount(it)
                    } ?: EMPTY,
                    value = this.amountFilter.minAmount
                ),
                maxAmount = FormattedField(
                    formattedValue = this.amountFilter.maxAmount?.let {
                        formatterManager.formatAmount(it)
                    } ?: EMPTY,
                    value = this.amountFilter.maxAmount
                ),
                errorResId = null
            ),
            typeFilter = this.typeFilter,
            categoryFilter = CategoryPaymentMethodFilterState(
                isBottomSheetVisible = false,
                options = this.categoryFilter
            ),
            paymentMethodFilter = CategoryPaymentMethodFilterState(
                isBottomSheetVisible = false,
                options = this.paymentMethodFilter
            ),
            tagsFilter = CategoryPaymentMethodFilterState(
                isBottomSheetVisible = false,
                options = this.tags
            )
        )
    }

    private fun getDefaultFilterState(): FilterState {
        return FilterState(
            dateFilter = DateFilterState(
                from = FormattedField(
                    formattedValue = EMPTY,
                    value = 0
                ),
                to = FormattedField(
                    formattedValue = EMPTY,
                    value = 0
                )
            ),
            amountFilter = AmountFilterState(
                minAmount = FormattedField(EMPTY, null),
                maxAmount = FormattedField(EMPTY, null)
            ),
            typeFilter = null,
            paymentMethodFilter = CategoryPaymentMethodFilterState(
                false,
                emptyList()
            ),
            categoryFilter = CategoryPaymentMethodFilterState(
                false,
                emptyList()
            ),
            tagsFilter = CategoryPaymentMethodFilterState(
                false,
                emptyList()
            )
        )
    }

}