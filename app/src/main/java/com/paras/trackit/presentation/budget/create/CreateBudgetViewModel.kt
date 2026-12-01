package com.paras.trackit.presentation.budget.create

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.budget.CreateBudgetUseCase
import com.paras.trackit.domain.budget.FetchBudgetUseCase
import com.paras.trackit.domain.budget.FetchCategoriesUseCase
import com.paras.trackit.domain.budget.UpdateBudgetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class CreateBudgetViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchCategoriesUseCase: FetchCategoriesUseCase,
    private val fetchBudgetUseCase: FetchBudgetUseCase,
    private val createBudgetUseCase: CreateBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val formatterManager: FormatterManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<CreateBudgetState, CreateBudgetIntent, CreateBudgetEffect>() {
    override fun initialState(): CreateBudgetState {
        return CreateBudgetState()
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: CreateBudgetIntent) {
        when (intent) {
            is CreateBudgetIntent.LoadData -> {
                setState {
                    copy(
                        ctaTextResId = if (intent.budgetId != null) R.string.update_budget else R.string.create_budget
                    )
                }
                loadData(intent.budgetId)
            }

            is CreateBudgetIntent.BackClicked -> {
                sendEffect(CreateBudgetEffect.NavigateBack)
            }

            is CreateBudgetIntent.BudgetNameUpdated -> {
                setState {
                    copy(
                        budgetName = currentState().budgetName.copy(
                            text = intent.budgetName,
                            data = intent.budgetName,
                            errorMessage = currentState().budgetName.errorMessage.takeIf { intent.budgetName.isEmpty() }
                        )
                    )
                }
            }

            is CreateBudgetIntent.BudgetAmountUpdated -> {
                setState {
                    copy(
                        budgetAmount = currentState().budgetAmount.copy(
                            text = intent.budgetAmount,
                            data = formatterManager.fetchAmountFromString(intent.budgetAmount),
                            errorMessage = currentState().budgetAmount.errorMessage.takeIf { intent.budgetAmount.isEmpty() }
                        )
                    )
                }
            }

            is CreateBudgetIntent.BudgetCategorySelected -> {
                setState {
                    copy(
                        budgetCategories = currentState().budgetCategories.map {
                            if (it.id == intent.categoryId) {
                                it.copy(isSelected = true)
                            } else {
                                it.copy(isSelected = false)
                            }
                        }
                    )
                }
            }

            is CreateBudgetIntent.BudgetStartDateSelected -> {
                setState {
                    copy(
                        budgetStartDate = currentState().budgetStartDate.copy(
                            text = formatterManager.formatDate(
                                timestamp = intent.date
                            ),
                            data = intent.date,
                            errorMessage = currentState().budgetStartDate.errorMessage.takeIf { intent.date == 0L }
                        ),
                        isBudgetStartDatePickerVisible = false
                    )
                }
            }

            is CreateBudgetIntent.BudgetEndDateSelected -> {
                setState {
                    copy(
                        budgetEndDate = currentState().budgetEndDate.copy(
                            text = formatterManager.formatDate(
                                timestamp = intent.date
                            ),
                            data = intent.date,
                            errorMessage = currentState().budgetEndDate.errorMessage.takeIf { intent.date == 0L }
                        ),
                        isBudgetEndDatePickerVisible = false
                    )
                }
            }

            is CreateBudgetIntent.BudgetCategoryClicked -> {
                setState { copy(isCategoryDropDownVisible = true) }
            }

            is CreateBudgetIntent.DismissBudgetCategory -> {
                setState { copy(isCategoryDropDownVisible = false) }
            }

            is CreateBudgetIntent.BudgetStartDateClicked -> {
                setState { copy(isBudgetStartDatePickerVisible = true) }
            }

            is CreateBudgetIntent.DismissBudgetStartDatePicker -> {
                setState { copy(isBudgetStartDatePickerVisible = false) }
            }

            is CreateBudgetIntent.BudgetEndDateClicked -> {
                setState { copy(isBudgetEndDatePickerVisible = true) }
            }

            is CreateBudgetIntent.DismissBudgetEndDatePicker -> {
                setState { copy(isBudgetEndDatePickerVisible = false) }
            }

            is CreateBudgetIntent.SaveBudgetClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = if (currentState().budgetId != null) AnalyticsScreenNames.EDIT_BUDGET_SCREEN else AnalyticsScreenNames.CREATE_BUDGET_SCREEN,
                    action = if (currentState().budgetId != null) "update_budget_clicked" else "save_budget_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "save_budget_button"
                )
                createBudget()
            }
        }
    }

    private fun loadData(budgetId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoading = true,
                    errorMessage = null,
                    budgetId = budgetId
                )
            }
            val budgetDetailDeferred = async {
                budgetId?.let {
                    fetchBudgetUseCase(budgetId = it)
                } ?: run {
                    Resource.Success(null)
                }
            }
            val fetchCategoriesDeferred = async { fetchCategoriesUseCase() }
            val categories = fetchCategoriesDeferred.await()
            val budgetDetail = budgetDetailDeferred.await()
            when (categories) {
                is Resource.Success -> {
                    Timber.d("Categories loaded successfully: ${categories.data}")
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = null,
                            budgetCategories = categories.data
                        )
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = FormattedField(
                                categories.error.error ?: EMPTY,
                                R.string.text_budget_metadata_load_failed
                            )
                        )
                    }
                    return@launch
                }

                else -> {}
            }

            when (budgetDetail) {
                is Resource.Success -> {
                    setState {
                        copy(
                            budgetName = currentState().budgetName.copy(
                                text = budgetDetail.data?.name ?: EMPTY,
                                data = budgetDetail.data?.name
                            ),
                            budgetAmount = currentState().budgetAmount.copy(
                                text = budgetDetail.data?.amount?.formattedValue ?: EMPTY,
                                data = budgetDetail.data?.amount?.value
                            ),
                            budgetStartDate = currentState().budgetStartDate.copy(
                                text = budgetDetail.data?.startDate?.formattedValue ?: EMPTY,
                                data = budgetDetail.data?.startDate?.value
                            ),
                            budgetEndDate = currentState().budgetEndDate.copy(
                                text = budgetDetail.data?.endDate?.formattedValue ?: EMPTY,
                                data = budgetDetail.data?.endDate?.value
                            ),
                            budgetCategories = currentState().budgetCategories.map {
                                if (it.id == budgetDetail.data?.categoryId) {
                                    it.copy(isSelected = true)
                                } else {
                                    it.copy(isSelected = false)
                                }
                            }
                        )
                    }
                }

                is Resource.Error -> {
                    sendEffect(
                        CreateBudgetEffect.ShowToast(
                            FormattedField(
                                budgetDetail.error.error ?: EMPTY,
                                R.string.err_budget_failed_to_load
                            ),
                            ToastType.Error
                        )
                    )
                }

                else -> {}
            }
        }
    }

    private fun validateInput(): Boolean {
        var isValid = true
        setState {
            copy(
                budgetName = currentState().budgetName.copy(
                    isError = false,
                    errorMessage = null
                ),
                budgetAmount = currentState().budgetAmount.copy(
                    isError = false,
                    errorMessage = null
                ),
                budgetStartDate = currentState().budgetStartDate.copy(
                    isError = false,
                    errorMessage = null
                ),
                budgetEndDate = currentState().budgetEndDate.copy(
                    isError = false,
                    errorMessage = null
                )
            )
        }
        if (currentState().budgetName.text.isEmpty()) {
            isValid = false
            setState {
                copy(
                    budgetName = currentState().budgetName.copy(
                        isError = true,
                        errorMessage = FormattedField(EMPTY, R.string.err_budget_name_cannot_empty)
                    )
                )
            }
        }
        if (currentState().budgetAmount.data == null) {
            isValid = false
            setState {
                copy(
                    budgetAmount = currentState().budgetAmount.copy(
                        isError = true,
                        errorMessage = FormattedField(
                            EMPTY,
                            R.string.err_budget_amount_cannot_empty
                        )
                    )
                )
            }
        }
        val amount = currentState().budgetAmount.data
        if (amount != null && amount <= 0.0) {
            isValid = false
            setState {
                copy(
                    budgetAmount = currentState().budgetAmount.copy(
                        isError = true,
                        errorMessage = FormattedField(EMPTY, R.string.err_budget_amount_invalid)
                    )
                )
            }
        }
        if (currentState().budgetStartDate.data == null) {
            isValid = false
            setState {
                copy(
                    budgetStartDate = currentState().budgetStartDate.copy(
                        isError = true,
                        errorMessage = FormattedField(EMPTY, R.string.err_budget_start_date_invalid)
                    )
                )
            }
        }
        if (currentState().budgetEndDate.data == null) {
            isValid = false
            setState {
                copy(
                    budgetEndDate = currentState().budgetEndDate.copy(
                        isError = true,
                        errorMessage = FormattedField(EMPTY, R.string.err_budget_end_date_invalid)
                    )
                )
            }
        }
        return isValid
    }

    private fun createBudget() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!validateInput()) {
                return@launch
            }
            setState {
                copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            val selectedCategoryId = currentState().budgetCategories.find { it.isSelected }?.id
            val currentBudgetId = currentState().budgetId
            val result = if (currentBudgetId != null) {
                updateBudgetUseCase(
                    budgetId = currentBudgetId,
                    name = currentState().budgetName.text,
                    amount = currentState().budgetAmount.data ?: 0.0,
                    categoryId = selectedCategoryId,
                    startDate = currentState().budgetStartDate.data ?: 0,
                    endDate = currentState().budgetEndDate.data ?: 0
                )
            } else {
                createBudgetUseCase(
                    name = currentState().budgetName.text,
                    amount = currentState().budgetAmount.data ?: 0.0,
                    categoryId = selectedCategoryId,
                    startDate = currentState().budgetStartDate.data ?: 0,
                    endDate = currentState().budgetEndDate.data ?: 0
                )
            }
            when (result) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = null,
                            hasChanges = true
                        )
                    }
                    sendEffect(
                        CreateBudgetEffect.ShowToast(
                            FormattedField(
                                EMPTY,
                                R.string.text_budget_created_successfully.takeIf { currentState().budgetId == null }
                                    ?: R.string.text_budget_updated_successfully),
                            ToastType.Success
                        )
                    )
                    sendEffect(CreateBudgetEffect.NavigateBack)
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false
                        )
                    }
                    sendEffect(
                        CreateBudgetEffect.ShowToast(
                            FormattedField(
                                result.error.error ?: EMPTY,
                                R.string.text_budget_creation_failed.takeIf { currentState().budgetId == null }
                                    ?: R.string.text_budget_update_failed
                            ),
                            ToastType.Error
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
                setState {
                    copy(networkState = state)
                }
            }
        }
    }

}