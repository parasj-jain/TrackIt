package com.paras.trackit.presentation.categories.listing

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.categories.FetchCategoryListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchAllCategoryListUseCase: FetchCategoryListUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<CategoryListState, CategoryIntent, CategoryEffect>() {
    override fun initialState(): CategoryListState {
        return CategoryListState()
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: CategoryIntent) {
        when (intent) {
            is CategoryIntent.LoadData -> {
                setState {
                    copy(
                        isLoading = true
                    )
                }
                fetchCategories()
            }

            is CategoryIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChange) }
            }

            is CategoryIntent.Refresh -> {
                setState {
                    copy(
                        isRefreshing = true
                    )
                }
                fetchCategories(isForceRefresh = true)
            }
            is CategoryIntent.OnBackButtonClicked -> {
                sendEffect(CategoryEffect.NavigateBack)
            }
            is CategoryIntent.OnCategoryClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_LIST_SCREEN,
                    action = "category_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.categoryId
                )
                sendEffect(CategoryEffect.NavigateToCategoryDetail(intent.categoryId))
            }
            is CategoryIntent.OnAddCategoryClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_LIST_SCREEN,
                    action = "add_category_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "add_category_button"
                )
                sendEffect(CategoryEffect.NavigateToAddCategory)
            }
            is CategoryIntent.OnEditCategoryClick -> {

            }
            is CategoryIntent.OnDeleteCategoryClick -> {

            }
            is CategoryIntent.OnTypeSelected -> {
                if (currentState().selectedType == intent.type) return
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CATEGORY_LIST_SCREEN,
                    action = "category_type_selected",
                    componentType = AnalyticsComponentType.TAB,
                    componentName = intent.type
                )
                setState {
                    copy(
                        selectedType = intent.type,
                        uiCategories = currentState().categories.filter { it.type == intent.type }
                    )
                }
            }
        }
    }

    private fun fetchCategories(isForceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceRefresh &&
                (currentState().state is Resource.Success ||
                        currentState().state is Resource.Loading)
            ) {
                setState { copy(isLoading = false, isRefreshing = false) }
                return@launch
            }
            setState {
                copy(
                    state = Resource.Loading(),
                    errorMessage = null
                )
            }
            when (val result = fetchAllCategoryListUseCase()) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Success(Unit),
                            categories = result.data,
                            uiCategories = result.data.filter { it.type == currentState().selectedType }
                        )
                    }
                }
                is Resource.Error -> {
                    if (isForceRefresh.not()) {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                state = Resource.Error(result.error),
                                errorMessage = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_loading_categories_subtitle
                                )
                            )
                        }
                    } else {
                        sendEffect(
                            CategoryEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_loading_categories_subtitle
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

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    fetchCategories(true)
                }
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}