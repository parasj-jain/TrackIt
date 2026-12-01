package com.paras.trackit.presentation.transactions.addUpdate

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.ValueConstants
import com.paras.trackit.core.util.getCurrencySymbol
import com.paras.trackit.domain.models.toDropDownItem
import com.paras.trackit.domain.tags.CreateTagUseCase
import com.paras.trackit.domain.transaction.CreateTransactionUseCase
import com.paras.trackit.domain.transaction.EditTransactionUseCase
import com.paras.trackit.domain.transaction.FetchTransactionAddPageUseCase
import com.paras.trackit.domain.transaction.FetchTransactionUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class TransactionAddEditViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val editTransactionUseCase: EditTransactionUseCase,
    private val fetchTransactionAddPageUseCase: FetchTransactionAddPageUseCase,
    private val fetchTransactionUseCase: FetchTransactionUseCase,
    private val createTagUseCase: CreateTagUseCase,
    private val formatterManager: FormatterManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<TransactionAddEditState, TransactionAddEditIntent, TransactionAddEditEffect>() {

    init {
        observeNetworkState()
        val currentDate = Calendar.getInstance().timeInMillis
        setState {
            copy(
                date = currentState().date.copy(
                    date = FormattedField(
                        value = currentDate,
                        formattedValue = formatterManager.formatDateWithTime(currentDate)
                    )
                ),
                currency = userPreferencesManager.userPreferences.value.currency,
                currencySymbol = getCurrencySymbol(userPreferencesManager.userPreferences.value.currency)
            )
        }
    }

    override fun initialState(): TransactionAddEditState {
        return TransactionAddEditState()
    }

    override suspend fun handleIntent(intent: TransactionAddEditIntent) {
        when (intent) {
            is TransactionAddEditIntent.LoadData -> {
                setState {
                    copy(
                        transactionId = intent.transactionId,
                        isEdit = intent.transactionId != null
                    )
                }
                loadData()
            }

            is TransactionAddEditIntent.OnBackClicked -> {
                sendEffect(TransactionAddEditEffect.NavigateBack)
            }

            is TransactionAddEditIntent.OnDateClicked -> {
                setState {
                    copy(
                        date = currentState().date.copy(
                            isDatePickerVisible = true
                        )
                    )
                }
            }

            is TransactionAddEditIntent.OnCategoryClicked -> {
                setState {
                    copy(
                        category = currentState().category.copy(
                            isBottomSheetVisible = true
                        )
                    )
                }
            }

            is TransactionAddEditIntent.OnPaymentMethodClicked -> {
                setState {
                    copy(
                        paymentMethod = currentState().paymentMethod.copy(
                            isBottomSheetVisible = true
                        )
                    )
                }
            }

            is TransactionAddEditIntent.OnTagClicked -> {
                setState {
                    copy(
                        tags = currentState().tags.copy(
                            isBottomSheetVisible = true
                        )
                    )
                }
            }

            is TransactionAddEditIntent.SaveClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = if (currentState().isEdit) AnalyticsScreenNames.EDIT_TRANSACTION_SCREEN else AnalyticsScreenNames.ADD_TRANSACTION_SCREEN,
                    action = if (currentState().isEdit) "update_transaction_clicked" else "save_transaction_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "save_transaction_button"
                )
                setState {
                    copy(isLoadingDialog = true)
                }
                currentState().transactionId?.let {
                    updateTransaction()
                } ?: run { createTransaction() }
            }

            is TransactionAddEditIntent.DismissDatePicker -> {
                setState {
                    copy(
                        date = currentState().date.copy(
                            isDatePickerVisible = false
                        )
                    )
                }
            }

            is TransactionAddEditIntent.SetDate -> {
                setState {
                    copy(
                        date = currentState().date.copy(
                            date = intent.date?.let {
                                FormattedField(
                                    formattedValue = formatterManager.formatDateWithTime(it),
                                    value = it
                                )
                            })
                    )
                }
            }

            is TransactionAddEditIntent.DismissCategoryBottomSheet -> {
                setState {
                    copy(
                        category = currentState().category.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
            }

            is TransactionAddEditIntent.DismissPaymentMethodBottomSheet -> {
                setState {
                    copy(
                        paymentMethod = currentState().paymentMethod.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
            }

            is TransactionAddEditIntent.DismissTagBottomSheet -> {
                setState {
                    copy(
                        tags = currentState().tags.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
            }

            is TransactionAddEditIntent.SelectCategory -> {
                setState {
                    copy(
                        category = currentState().category.copy(
                            isBottomSheetVisible = false,
                            entities = currentState().category.entities.map { category ->
                                category.copy(
                                    isSelected = category.id == intent.id
                                )
                            }
                        )
                    )
                }
            }

            is TransactionAddEditIntent.CreateCategory -> {
                setState {
                    copy(
                        category = currentState().category.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
                sendEffect(TransactionAddEditEffect.NavigateCreateCategory)
            }

            is TransactionAddEditIntent.CreatePaymentMethod -> {
                setState {
                    copy(
                        paymentMethod = currentState().paymentMethod.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
                sendEffect(TransactionAddEditEffect.NavigateCreatePaymentMethod)
            }

            is TransactionAddEditIntent.SelectPaymentMethod -> {
                setState {
                    copy(
                        paymentMethod = currentState().paymentMethod.copy(
                            isBottomSheetVisible = false,
                            entities = currentState().paymentMethod.entities.map { paymentMethod ->
                                paymentMethod.copy(
                                    isSelected = paymentMethod.id == intent.id
                                )
                            })
                    )
                }
            }

            is TransactionAddEditIntent.SelectTag -> {
                setState {
                    copy(
                        tags = currentState().tags.copy(
                            entities = currentState().tags.entities.map { tag ->
                                tag.copy(isSelected = (!tag.isSelected).takeIf { tag.id == intent.id }
                                    ?: tag.isSelected)
                            })
                    )
                }
            }

            is TransactionAddEditIntent.CreateTag -> {
                setState {
                    copy(
                        createTagState = currentState().createTagState.copy(
                            isDialogVisible = true
                        ), tags = currentState().tags.copy(
                            isBottomSheetVisible = false
                        )
                    )
                }
            }

            is TransactionAddEditIntent.DismissCreateTagDialog -> {
                setState {
                    copy(
                        createTagState = currentState().createTagState.copy(
                            isDialogVisible = false, tag = InputFieldState()
                        ),
                    )
                }
            }

            is TransactionAddEditIntent.SetHasChanges -> {
                setState {
                    copy(
                        hasChanges = intent.hasChanges
                    )
                }
            }

            is TransactionAddEditIntent.UpdateNewTag -> {
                setState {
                    copy(
                        createTagState = currentState().createTagState.copy(
                            tag = currentState().createTagState.tag.copy(
                                text = intent.tag,
                                data = intent.tag,
                                errorMessage = currentState().createTagState.tag.errorMessage?.takeIf { intent.tag.isEmpty() })
                        ),
                    )
                }
            }

            is TransactionAddEditIntent.CreateTagFromDialog -> {
                currentState().createTagState.tag.text.takeIf { it.isNotEmpty() }?.let {
                    createTag()
                } ?: run {
                    setState {
                        copy(
                            createTagState = currentState().createTagState.copy(
                                tag = currentState().createTagState.tag.copy(
                                    errorMessage = FormattedField(EMPTY, R.string.error_empty_tag)
                                )
                            )
                        )
                    }
                }
            }

            is TransactionAddEditIntent.SetTransactionType -> {
                setState {
                    copy(
                        transactionType = intent.transactionType,
                        category = currentState().category.copy(
                            entities = currentState().category.entities.map { it.copy(isSelected = false) }
                        )
                    )
                }
            }

            is TransactionAddEditIntent.SetAmount -> {
                setState { copy(amount = intent.amount) }
            }

            is TransactionAddEditIntent.SetDetails -> {
                setState {
                    copy(
                        details = currentState().details.copy(
                            text = intent.details,
                            data = intent.details
                        )
                    )
                }
            }

            is TransactionAddEditIntent.SetMerchantName -> {
                setState {
                    copy(
                        merchant = currentState().merchant.copy(
                            text = intent.merchantName,
                            data = intent.merchantName,
                            errorMessage = currentState().merchant.errorMessage.takeIf {
                                intent.merchantName.isEmpty()
                            }
                        )
                    )
                }
            }
        }
    }

    fun createTransaction() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = createTransactionUseCase.invoke(
                amount = currentState().amount ?: EMPTY,
                categoryId = currentState().category.entities.firstOrNull { it.isSelected }?.id
                    ?: EMPTY,
                type = ValueConstants.VALUE_EXPENSE.takeIf {
                    currentState().transactionType == TransactionType.Expense
                } ?: ValueConstants.VALUE_INCOME,
                date = currentState().date.date?.value ?: 0,
                currency = userPreferencesManager.userPreferences.value.currency,
                paymentMethod = currentState().paymentMethod.entities.firstOrNull { it.isSelected }?.id
                    ?: EMPTY,
                tags = currentState().tags.entities.filter { it.isSelected }.map { it.id },
                details = currentState().details.text,
                merchantName = currentState().merchant.text
            )
            when (result) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            hasChanges = true
                        )
                    }
                    sendEffect(
                        TransactionAddEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.data ?: EMPTY,
                                value = R.string.transaction_creation_success
                            ), toastType = ToastType.Success
                        )
                    )
                    sendEffect(TransactionAddEditEffect.NavigateBack)
                }

                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        TransactionAddEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.transaction_creation_failed
                            ), toastType = ToastType.Error
                        )
                    )
                }

                else -> {

                }
            }
        }
    }

    fun updateTransaction() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = editTransactionUseCase.invoke(
                transactionId = currentState().transactionId ?: EMPTY,
                amount = currentState().amount ?: EMPTY,
                categoryId = currentState().category.entities.firstOrNull { it.isSelected }?.id
                    ?: EMPTY,
                type = ValueConstants.VALUE_EXPENSE.takeIf {
                    currentState().transactionType == TransactionType.Expense
                } ?: ValueConstants.VALUE_INCOME,
                date = currentState().date.date?.value ?: 0,
                currency = userPreferencesManager.userPreferences.value.currency,
                paymentMethod = currentState().paymentMethod.entities.firstOrNull { it.isSelected }?.id
                    ?: EMPTY,
                tags = currentState().tags.entities.filter { it.isSelected }.map { it.id },
                details = currentState().details.text,
                merchantName = currentState().merchant.text
            )
            when (result) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            hasChanges = true
                        )
                    }
                    sendEffect(
                        TransactionAddEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.transaction_update_success
                            ), toastType = ToastType.Success
                        )
                    )
                    sendEffect(TransactionAddEditEffect.NavigateBack)
                }

                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        TransactionAddEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.transaction_update_failed
                            ), toastType = ToastType.Error
                        )
                    )
                }

                else -> {

                }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            val pageDataDeferred = async { fetchTransactionAddPageUseCase() }
            val transactionDetailDeferred = async {
                currentState().transactionId?.let {
                    fetchTransactionUseCase(transactionId = it)
                } ?: run {
                    Resource.Success(null)
                }
            }
            val pageData = pageDataDeferred.await()
            val transactionDetail = transactionDetailDeferred.await()
            if (transactionDetail is Resource.Error) {
                setState {
                    copy(
                        isLoading = false, errorMessage = FormattedField(
                            formattedValue = transactionDetail.error.error ?: EMPTY,
                            value = R.string.error_transaction_load
                        )
                    )
                }
                return@launch
            }
            when (pageData) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isLoadingDialog = false,
                            category = currentState().category.copy(
                                entities = pageData.data?.categories?.map {
                                    it.copy(
                                        isSelected = it.id == userPreferencesManager.userPreferences.value.categoryId
                                    )
                                } ?: emptyList()
                            ),
                            paymentMethod = currentState().paymentMethod.copy(
                                entities = pageData.data?.paymentMethods?.map {
                                    it.copy(
                                        isSelected = it.id == userPreferencesManager.userPreferences.value.paymentMethodId
                                    )
                                } ?: emptyList()
                            ),
                            tags = currentState().tags.copy(
                                entities = pageData.data?.tags ?: emptyList()
                            )
                        )
                    }
                    if (transactionDetail is Resource.Success && transactionDetail.data != null) {
                        setState {
                            copy(
                                details = currentState().details.copy(
                                    text = transactionDetail.data.notes ?: EMPTY,
                                    data = transactionDetail.data.notes ?: EMPTY,
                                    errorMessage = null
                                ),
                                merchant = currentState().merchant.copy(
                                    text = transactionDetail.data.merchant,
                                    data = transactionDetail.data.merchant,
                                    errorMessage = null
                                ),
                                amount = transactionDetail.data.amount.value.toString(),
                                category = currentState().category.copy(
                                    entities = currentState().category.entities.map {
                                        if (it.id == transactionDetail.data.category.id) it.copy(
                                            isSelected = true
                                        )
                                        else it
                                    }
                                ),
                                paymentMethod = currentState().paymentMethod.copy(
                                    entities = currentState().paymentMethod.entities.map {
                                        if (it.id == transactionDetail.data.paymentMethod.id) it.copy(
                                            isSelected = true
                                        )
                                        else it
                                    }),
                                tags = currentState().tags.copy(
                                    entities = currentState().tags.entities.map {
                                        if (transactionDetail.data.tags.map { entity -> entity.id }
                                                .contains(it.id)) it.copy(isSelected = true)
                                        else it
                                    }),
                                date = currentState().date.copy(
                                    date = transactionDetail.data.date
                                )
                            )
                        }
                    } else if (currentState().transactionId == null && currentState().date.date == null) {
                        val currentTimestamp = SystemClock.elapsedRealtime()
                        setState {
                            copy(
                                date = currentState().date.copy(
                                    date = FormattedField(
                                        formattedValue = formatterManager.formatDateWithTime(
                                            currentTimestamp
                                        ), value = currentTimestamp
                                    )
                                )
                            )
                        }
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = FormattedField(
                                formattedValue = pageData.error.error ?: EMPTY,
                                value = R.string.error_transaction_meta_to_update.takeIf { transactionId != null }
                                    ?: R.string.error_transaction_meta_to_create))
                    }
                }

                else -> {

                }
            }
        }
    }

    fun createTag() {
        viewModelScope.launch(Dispatchers.IO) {
            currentState().createTagState.tag.text.let {
                setState {
                    copy(
                        isLoadingDialog = true
                    )
                }
                when (val result = createTagUseCase(it)) {
                    is Resource.Success -> {
                        setState {
                            copy(
                                isLoadingDialog = false,
                                hasChanges = true,
                                tags = currentState().tags.copy(
                                    entities = currentState().tags.entities + result.data.toDropDownItem()
                                ),
                                createTagState = currentState().createTagState.copy(
                                    isDialogVisible = false,
                                    tag = InputFieldState()
                                )
                            )
                        }
                        sendEffect(
                            TransactionAddEditEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY, value = R.string.tag_created_success
                                ), toastType = ToastType.Success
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
                            TransactionAddEditEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.tag_created_failed
                                ), toastType = ToastType.Error
                            )
                        )
                    }

                    is Resource.Loading -> {

                    }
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