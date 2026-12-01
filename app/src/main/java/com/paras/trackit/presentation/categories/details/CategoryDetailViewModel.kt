package com.paras.trackit.presentation.categories.details

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.categories.DeleteCategoryUseCase
import com.paras.trackit.domain.categories.FetchCategoryDetailPageUseCase
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchAllTransaction: FetchAllTransactionsUseCase,
    private val fetchCategoryDetailPageUseCase: FetchCategoryDetailPageUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase,
    private val formatterManager: FormatterManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<CategoryDetailState, CategoryDetailIntent, CategoryDetailEffect>() {
    override fun initialState(): CategoryDetailState {
        return CategoryDetailState(
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            categoryId = EMPTY,
            categoryName = EMPTY,
            categoryType = EMPTY,
            categoryDescription = EMPTY,
            totalAmount = "",
            spends = emptyList(),
            transactions = emptyList(),
            budgets = emptyList()
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: CategoryDetailIntent) {
        when (intent) {
            is CategoryDetailIntent.LoadData -> {
                setState {
                    copy(
                        isLoading = true,
                        categoryId = intent.categoryId
                    )
                }
                loadData()
            }

            is CategoryDetailIntent.Refresh -> {
                setState {
                    copy(
                        isRefreshing = true
                    )
                }
                loadData(isForceLoad = true)
            }

            is CategoryDetailIntent.OnBackPressed -> {
                sendEffect(CategoryDetailEffect.NavigateBack)
            }

            is CategoryDetailIntent.OnTransactionClick -> {
                sendEffect(CategoryDetailEffect.NavigateToTransactionDetail(intent.transactionId))
            }

            is CategoryDetailIntent.OnBudgetSeeAllClicked -> {
                sendEffect(CategoryDetailEffect.NavigateToBudgetList)
            }

            is CategoryDetailIntent.OnEditCategoryClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_DETAIL_SCREEN,
                    action = "edit_category_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "edit_button"
                )
                sendEffect(CategoryDetailEffect.NavigateToEditCategory(currentState().categoryId))
            }

            is CategoryDetailIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChanges) }
            }

            is CategoryDetailIntent.OnDeleteCategoryClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_DETAIL_SCREEN,
                    action = "delete_category_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "delete_button"
                )
                setState { copy(isDeleteConfirmationDialogVisible = true) }
            }

            is CategoryDetailIntent.OnDeleteCategoryConfirmClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_DETAIL_SCREEN,
                    action = "delete_category_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_button"
                )
                setState { copy(isLoadingDialog = true) }
                deleteCategory()
            }

            is CategoryDetailIntent.DismissDeleteCategoryBottomSheet -> {
                setState { copy(isDeleteConfirmationDialogVisible = false) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactionsFlow: Flow<PagingData<TransactionDomainModel>> = state
        .map { it.categoryId }
        .distinctUntilChanged()
        .flatMapLatest { _ ->
            fetchAllTransaction(
                from = null,
                to = null,
                minAmount = null,
                maxAmount = null,
                type = null,
                categories = listOf(currentState().categoryId),
                paymentMethods = emptyList(),
                tags = emptyList()
            ).cachedIn(viewModelScope)
        }

    private fun loadData(isForceLoad: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceLoad && (
                        currentState().state is Resource.Success ||
                                currentState().state is Resource.Loading
                        )
            ) {
                setState { copy(isLoading = false, isRefreshing = false) }
                return@launch
            }
            setState {
                copy(
                    errorMessage = null
                )
            }
            when (val result = fetchCategoryDetailPageUseCase(currentState().categoryId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Success(Unit),
                            categoryId = result.data.overview.id,
                            categoryName = result.data.overview.name,
                            categoryType = result.data.overview.type,
                            categoryIconUrl = result.data.overview.icon,
                            categoryDescription = result.data.overview.description,
                            totalAmount = result.data.graphData.takeIf { it.isNotEmpty() }
                                ?.sumOf { it.amount }?.toDouble()?.let {
                                    formatterManager.formatAmount(it)
                                } ?: EMPTY,
                            spends = result.data.graphData,
                            budgets = result.data.budgets
                        )
                    }
                }

                is Resource.Error -> {
                    if (isForceLoad.not()) {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                state = Resource.Error(result.error),
                                errorMessage = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_fetching_category_detail_subtitle
                                )
                            )
                        }
                    } else {
                        sendEffect(
                            CategoryDetailEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_fetching_category_detail_subtitle
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    }
                }

                else -> {

                }
            }
        }
    }

    private fun deleteCategory() {
        viewModelScope.launch(Dispatchers.IO) {
            when (deleteCategoryUseCase(currentState().categoryId)) {
                is Resource.Success -> {
                    setState { copy(isLoadingDialog = false, hasChanges = true) }
                    sendEffect(
                        CategoryDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.category_delete_success
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(CategoryDetailEffect.NavigateBack)
                }

                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        CategoryDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.category_delete_error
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

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    loadData(true)
                }
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}