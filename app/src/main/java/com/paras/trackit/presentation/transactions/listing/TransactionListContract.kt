package com.paras.trackit.presentation.transactions.listing

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel

data class DateFilterState(
    val isFromDatePopupVisible: Boolean = false,
    val isToDatePopupVisible: Boolean = false,
    val from: FormattedField<Long>,
    val to: FormattedField<Long>,
    val errorResId: Int? = null
)

data class AmountFilterState(
    val minAmount: FormattedField<Double?>? = null,
    val maxAmount: FormattedField<Double?>? = null,
    val errorResId: Int? = null
)

data class CategoryPaymentMethodFilterState(
    val isBottomSheetVisible: Boolean = false,
    val options: List<DropDownItemModel>
)

data class FilterState(
    val isDatePopupVisible: Boolean = false,
    val dateSelection: String? = null,
    val dateFilter: DateFilterState,
    val amountFilter: AmountFilterState,
    val typeFilter: String? = null,
    val paymentMethodFilter: CategoryPaymentMethodFilterState,
    val categoryFilter: CategoryPaymentMethodFilterState,
    val tagsFilter: CategoryPaymentMethodFilterState
)

data class TransactionListState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isError: Boolean,
    val errorMessage: FormattedField<Int?>?,
    val isFilterShowing: Boolean,
    val isSearchVisible: Boolean = false,
    val searchQuery: String = "",
    val transactions: List<TransactionDomainModel>,
    val groupedTransaction: Map<String, List<TransactionDomainModel>>,
    val filterState: FilterState,
    val appliedFilterDomainModel: FilterDomainModel?,
    val hasChanges: Boolean = false
) : UiState

sealed interface TransactionListIntent : UiIntent {
    object LoadData : TransactionListIntent
    object Refresh : TransactionListIntent
    object ToggleSearch : TransactionListIntent
    data class OnSearchQueryChanged(val query: String) : TransactionListIntent
    object ClearSearchQuery : TransactionListIntent
    class TransactionClicked(val transactionId: String) : TransactionListIntent
    object FilterClicked : TransactionListIntent
    object ClearFilterClicked: TransactionListIntent
    object BackClicked: TransactionListIntent
    object CloseFilterView: TransactionListIntent
    object OnFromDateClicked : TransactionListIntent
    object OnToDateClicked : TransactionListIntent
    class OnDateFilterApplied(val timestamp: Long?) : TransactionListIntent
    class OnAmountFilterApplied(val min: Double?, val max: Double?) : TransactionListIntent
    class OnTypeFilterApplied(val selectedType: String?) : TransactionListIntent
    class OnPaymentMethodFilterClicked(val itemId: String) : TransactionListIntent
    class OnCategoryFilterClicked(val itemId: String) : TransactionListIntent
    class OnTagFilterClicked(val itemId: String) : TransactionListIntent
    object DismissDatePicker : TransactionListIntent
    object ShowFilterView : TransactionListIntent
    object ApplyFilter : TransactionListIntent
    object CategoryFilterClicked : TransactionListIntent
    object PaymentMethodFilterClicked : TransactionListIntent
    object TagsFilterClicked : TransactionListIntent
    object DismissFilterBottomSheet : TransactionListIntent
    data class ClearDateFilter(val clearApplied: Boolean) : TransactionListIntent
    data class ClearAmountFilter(val clearApplied: Boolean) : TransactionListIntent
    data class ClearTypeFilter(val clearApplied: Boolean) : TransactionListIntent
    data class ClearPaymentMethodFilter(val clearApplied: Boolean) : TransactionListIntent
    data class ClearCategoryFilter(val clearApplied: Boolean) : TransactionListIntent
    data class ClearTagsFilter(val clearApplied: Boolean) : TransactionListIntent
    object ClearAllFilters : TransactionListIntent
    data class SetRefreshing(val isRefreshing: Boolean) : TransactionListIntent
    data class SetHasChanges(val hasChanges: Boolean) : TransactionListIntent
}

sealed interface TransactionListEffect : UiEffect {
    class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : TransactionListEffect
    class NavigateToTransactionDetail(val transactionId: String) : TransactionListEffect
    object NavigateToBack : TransactionListEffect
}