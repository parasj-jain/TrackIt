package com.paras.trackit.presentation.categories.create

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.categories.CreateCategoryUseCase
import com.paras.trackit.domain.categories.FetchCategoryDetailUseCase
import com.paras.trackit.domain.categories.UpdateCategoryUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateEditCategoryViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val createCategoryUseCase: CreateCategoryUseCase,
    private val fetchCategoryDetailUseCase: FetchCategoryDetailUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<CreateCategoryState, CreateCategoryIntent, CreateCategoryEffect>() {
    override fun initialState(): CreateCategoryState {
        return CreateCategoryState(
            categoryName = InputFieldState(),
            categoryDescription = InputFieldState(),
            buttonText = R.string.create
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: CreateCategoryIntent) {
        when (intent) {
            is CreateCategoryIntent.LoadData -> {
                loadData(intent.categoryId)
                setState {
                    copy(
                        buttonText = R.string.edit,
                        isEdit = true
                    )
                }
            }

            is CreateCategoryIntent.BackClicked -> {
                sendEffect(CreateCategoryEffect.NavigateBack(hasChanges = false))
            }

            is CreateCategoryIntent.CategoryNameChanged -> {
                setState {
                    copy(
                        categoryName = currentState().categoryName.copy(
                            text = intent.name,
                            data = intent.name,
                            errorMessage = currentState().categoryName.errorMessage.takeIf { intent.name.isEmpty() }
                        )
                    )
                }
            }

            is CreateCategoryIntent.CategoryDescriptionChanged -> {
                setState {
                    copy(
                        categoryDescription = currentState().categoryDescription.copy(
                            text = intent.description,
                            data = intent.description,
                            errorMessage = currentState().categoryDescription.errorMessage.takeIf { intent.description.isEmpty() }
                        )
                    )
                }
            }

            is CreateCategoryIntent.TypeSelected -> {
                setState { copy(type = intent.type) }
            }

            is CreateCategoryIntent.CreateButtonClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = if (currentState().isEdit) AnalyticsScreenNames.EDIT_CATEGORY_SCREEN else AnalyticsScreenNames.CREATE_CATEGORY_SCREEN,
                    action = if (currentState().isEdit) "update_category_clicked" else "save_category_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "save_category_button"
                )
                createOrUpdateCategory(intent.categoryId)
            }
        }
    }

    private fun loadData(categoryId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = fetchCategoryDetailUseCase(categoryId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            categoryName = currentState().categoryName.copy(
                                text = result.data.name,
                                data = result.data.name
                            ),
                            categoryDescription = currentState().categoryDescription.copy(
                                text = result.data.description ?: "",
                                data = result.data.description
                            ),
                            type = TransactionType.Expense.takeIf {
                                TransactionType.Expense.type == result.data.type
                            } ?: TransactionType.Income
                        )
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.error_fetching_category_detail_subtitle
                            )
                        )
                    }
                }

                else -> {

                }
            }
        }
    }

    private fun createOrUpdateCategory(categoryId: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            var isValid = true
            setState {
                copy(
                    categoryName = currentState().categoryName.copy(
                        errorMessage = null
                    ),
                    categoryDescription = currentState().categoryDescription.copy(
                        errorMessage = null
                    )
                )
            }
            if (currentState().categoryName.text.isBlank()) {
                setState {
                    copy(
                        categoryName = currentState().categoryName.copy(
                            errorMessage = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.error_category_name_empty
                            )
                        )
                    )
                }
                isValid = false
            }
            if (currentState().categoryDescription.text.isBlank()) {
                setState {
                    copy(
                        categoryDescription = currentState().categoryDescription.copy(
                            errorMessage = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.error_category_description_empty
                            )
                        )
                    )
                }
                isValid = false
            }
            if (isValid.not()) {
                return@launch
            }
            setState {
                copy(
                    isLoadingDialog = true,
                    errorMessage = null,
                )
            }
            val result = if (categoryId != null) {
                updateCategoryUseCase(
                    categoryId = categoryId,
                    name = currentState().categoryName.text,
                    description = currentState().categoryDescription.text,
                    type = currentState().type
                )
            } else {
                createCategoryUseCase(
                    name = currentState().categoryName.text,
                    description = currentState().categoryDescription.text,
                    type = currentState().type
                )
            }
            when (result) {
                is Resource.Success -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(CreateCategoryEffect.NavigateBack(hasChanges = true))
                    sendEffect(
                        CreateCategoryEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.success_category_created.takeIf {
                                    categoryId == null
                                } ?: R.string.success_category_updated
                            ),
                            toastType = ToastType.Success
                        )
                    )
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoadingDialog = false
                        )
                    }
                    sendEffect(
                        CreateCategoryEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.failed_category_creation.takeIf {
                                    categoryId == null
                                } ?: R.string.failed_category_update
                            ),
                            toastType = ToastType.Success
                        )
                    )
                }

                else -> {
                    setState { copy(isLoading = false) }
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