package com.paras.trackit.presentation.paymentMethods.addUpdate

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.ValidatorManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.core.util.getPaymentType
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.domain.paymentMethods.CreatePaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.GetPaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.UpdatePaymentMethodUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentMethodCreateEditViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val createPaymentMethodUseCase: CreatePaymentMethodUseCase,
    private val updatePaymentMethodUseCase: UpdatePaymentMethodUseCase,
    private val getPaymentMethodUseCase: GetPaymentMethodUseCase,
    private val validatorManager: ValidatorManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<PaymentMethodCreateEditState, PaymentMethodCreateEditIntent, PaymentMethodCreateEditEffect>() {
    override fun initialState(): PaymentMethodCreateEditState {
        return PaymentMethodCreateEditState(
            paymentMethodTypes = listOf(
                DropDownItemModel(
                    id = PaymentMethodType.CreditCard.type,
                    title = PaymentMethodType.CreditCard.name,
                    iconPlaceholderResId = R.drawable.ic_card,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = PaymentMethodType.DebitCard.type,
                    title = PaymentMethodType.DebitCard.name,
                    iconPlaceholderResId = R.drawable.ic_card,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = PaymentMethodType.BankAccount.type,
                    title = PaymentMethodType.BankAccount.name,
                    iconPlaceholderResId = R.drawable.ic_bank_account,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = PaymentMethodType.Upi.type,
                    title = PaymentMethodType.Upi.name,
                    iconPlaceholderResId = R.drawable.ic_upi,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = PaymentMethodType.Wallet.type,
                    title = PaymentMethodType.Wallet.name,
                    iconPlaceholderResId = R.drawable.ic_wallet,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = PaymentMethodType.Cash.type,
                    title = PaymentMethodType.Cash.name,
                    iconPlaceholderResId = R.drawable.ic_cash,
                    isSelected = false
                )
            ),
            paymentMethodState = PaymentMethodState()
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: PaymentMethodCreateEditIntent) {
        when (intent) {
            is PaymentMethodCreateEditIntent.LoadData -> {
                setState {
                    copy(
                        paymentMethodState = currentState().paymentMethodState.copy(
                            id = intent.paymentMethodId ?: EMPTY
                        ),
                        isEdit = intent.paymentMethodId != null
                    )
                }
                if (intent.isEdit && !intent.paymentMethodId.isNullOrEmpty()) {
                    fetchPaymentMethodDetails(intent.paymentMethodId)
                }
            }

            is PaymentMethodCreateEditIntent.BackClicked -> {
                sendEffect(PaymentMethodCreateEditEffect.NavigateBack(false))
            }

            is PaymentMethodCreateEditIntent.TypeUpdated -> {
                val paymentMethodType = getPaymentType(intent.type)
                if (currentState().paymentMethodState.type == paymentMethodType)
                    return
                setState {
                    copy(
                        isPaymentTypeSelectorBottomSheetVisible = false,
                        paymentMethodState = currentState().paymentMethodState.copy(
                            type = paymentMethodType,
                            cardDetails = CardPaymentMethodDomainModel(
                                cardNumber = InputFieldState(),
                                cardNickName = InputFieldState()
                            ),
                            bankAccountDetails = BankAccountPaymentMethodDomainModel(
                                accountNumber = InputFieldState(),
                                accountNickName = InputFieldState()
                            ),
                            upiDetails = UPIPaymentMethodDomainModel(
                                upiId = InputFieldState(),
                                upiProvider = InputFieldState()
                            ),
                            walletDetails = WalletPaymentMethodDomainModel(
                                walletProvider = InputFieldState()
                            )
                        )
                    )
                }
            }

            is PaymentMethodCreateEditIntent.UpdateCardDetails -> {
                val cappedCardNumber = intent.cardNumber.filter { it.isDigit() }.take(4)
                setState {
                    copy(
                        paymentMethodState = currentState().paymentMethodState.copy(
                            cardDetails = currentState().paymentMethodState.cardDetails.copy(
                                cardNickName = currentState().paymentMethodState.cardDetails.cardNickName.copy(
                                    text = intent.cardNickName,
                                    data = intent.cardNickName,
                                    errorMessage = currentState().paymentMethodState.cardDetails.cardNickName.errorMessage?.takeIf {
                                        intent.cardNickName.isEmpty()
                                    }
                                ),
                                cardNumber = currentState().paymentMethodState.cardDetails.cardNumber.copy(
                                    text = cappedCardNumber,
                                    data = cappedCardNumber,
                                    errorMessage = currentState().paymentMethodState.cardDetails.cardNumber.errorMessage?.takeIf {
                                        cappedCardNumber.isEmpty()
                                    }
                                )
                            )
                        )
                    )
                }
            }

            is PaymentMethodCreateEditIntent.UpdateBankAccountDetails -> {
                val cappedAccountNumber = intent.accountNumber.filter { it.isDigit() }.take(6)
                setState {
                    copy(
                        paymentMethodState = currentState().paymentMethodState.copy(
                            bankAccountDetails = currentState().paymentMethodState.bankAccountDetails.copy(
                                accountNumber = currentState().paymentMethodState.bankAccountDetails.accountNumber.copy(
                                    text = cappedAccountNumber,
                                    data = cappedAccountNumber,
                                    errorMessage = currentState().paymentMethodState.bankAccountDetails.accountNumber.errorMessage?.takeIf {
                                        cappedAccountNumber.isEmpty()
                                    }
                                ),
                                accountNickName = currentState().paymentMethodState.bankAccountDetails.accountNickName.copy(
                                    text = intent.accountNickName,
                                    data = intent.accountNickName,
                                    errorMessage = currentState().paymentMethodState.bankAccountDetails.accountNickName.errorMessage?.takeIf {
                                        intent.accountNickName.isEmpty()
                                    }
                                )
                            )
                        )
                    )
                }
            }

            is PaymentMethodCreateEditIntent.UpdateUPIDetails -> {
                setState {
                    copy(
                        paymentMethodState = currentState().paymentMethodState.copy(
                            upiDetails = currentState().paymentMethodState.upiDetails.copy(
                                upiId = currentState().paymentMethodState.upiDetails.upiId.copy(
                                    text = intent.upiId,
                                    data = intent.upiId,
                                    errorMessage = currentState().paymentMethodState.upiDetails.upiId.errorMessage?.takeIf {
                                        intent.upiId.isEmpty()
                                    }
                                ),
                                upiProvider = currentState().paymentMethodState.upiDetails.upiProvider.copy(
                                    text = intent.upiProvider,
                                    data = intent.upiProvider,
                                    errorMessage = currentState().paymentMethodState.upiDetails.upiProvider.errorMessage?.takeIf {
                                        intent.upiProvider.isEmpty()
                                    }
                                )
                            )
                        )
                    )
                }
            }

            is PaymentMethodCreateEditIntent.UpdateWalletDetails -> {
                setState {
                    copy(
                        paymentMethodState = currentState().paymentMethodState.copy(
                            walletDetails = currentState().paymentMethodState.walletDetails.copy(
                                walletProvider = InputFieldState(
                                    text = intent.walletProvider,
                                    data = intent.walletProvider,
                                    errorMessage = currentState().paymentMethodState.walletDetails.walletProvider.errorMessage?.takeIf {
                                        intent.walletProvider.isEmpty()
                                    }
                                )
                            )
                        )
                    )
                }
            }

            is PaymentMethodCreateEditIntent.TypeSelectorClicked -> {
                setState { copy(isPaymentTypeSelectorBottomSheetVisible = true) }
            }

            is PaymentMethodCreateEditIntent.SavePaymentMethod -> {
                analyticsTracker.logScreenClicked(
                    screenName = if (currentState().isEdit) AnalyticsScreenNames.EDIT_PAYMENT_METHOD_SCREEN else AnalyticsScreenNames.CREATE_PAYMENT_METHOD_SCREEN,
                    action = if (currentState().isEdit) "update_payment_method_clicked" else "save_payment_method_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "save_payment_method_button"
                )
                if (validateInputs()) {
                    createOrUpdatePaymentMethod()
                }
            }

            is PaymentMethodCreateEditIntent.DismissPaymentTypeSelectorBottomSheet -> {
                setState { copy(isPaymentTypeSelectorBottomSheetVisible = false) }
            }
        }
    }

    private fun validateInputs(): Boolean {
        return when (currentState().paymentMethodState.type) {
            PaymentMethodType.CreditCard,
            PaymentMethodType.DebitCard -> {
                var isValid = true
                if (validatorManager.shouldNotBlank(currentState().paymentMethodState.cardDetails.cardNumber.text)) {
                    if (!validatorManager.isValid4Digit(currentState().paymentMethodState.cardDetails.cardNumber.text)) {
                        setState {
                            copy(
                                paymentMethodState = currentState().paymentMethodState.copy(
                                    cardDetails = currentState().paymentMethodState.cardDetails.copy(
                                        cardNumber = currentState().paymentMethodState.cardDetails.cardNumber.copy(
                                            errorMessage = FormattedField(
                                                formattedValue = EMPTY,
                                                value = R.string.card_number_invalid_error
                                            )
                                        )
                                    )
                                )
                            )
                        }
                        isValid = false
                    }
                } else {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                cardDetails = currentState().paymentMethodState.cardDetails.copy(
                                    cardNumber = currentState().paymentMethodState.cardDetails.cardNumber.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.card_number_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                if (!validatorManager.shouldNotBlank(currentState().paymentMethodState.cardDetails.cardNickName.text)) {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                cardDetails = currentState().paymentMethodState.cardDetails.copy(
                                    cardNickName = currentState().paymentMethodState.cardDetails.cardNickName.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.card_nickname_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                isValid
            }

            PaymentMethodType.BankAccount -> {
                var isValid = true
                if (validatorManager.shouldNotBlank(currentState().paymentMethodState.bankAccountDetails.accountNumber.text)) {
                    if (!validatorManager.isValid6Digit(currentState().paymentMethodState.bankAccountDetails.accountNumber.text)) {
                        setState {
                            copy(
                                paymentMethodState = currentState().paymentMethodState.copy(
                                    bankAccountDetails = currentState().paymentMethodState.bankAccountDetails.copy(
                                        accountNumber = currentState().paymentMethodState.bankAccountDetails.accountNumber.copy(
                                            errorMessage = FormattedField(
                                                formattedValue = EMPTY,
                                                value = R.string.enter_bank_account_number_invalid_error
                                            )
                                        )
                                    )
                                )
                            )
                        }
                        isValid = false
                    }
                } else {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                bankAccountDetails = currentState().paymentMethodState.bankAccountDetails.copy(
                                    accountNumber = currentState().paymentMethodState.bankAccountDetails.accountNumber.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.bank_account_last_6_digits_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                if (!validatorManager.shouldNotBlank(currentState().paymentMethodState.bankAccountDetails.accountNickName.text)) {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                bankAccountDetails = currentState().paymentMethodState.bankAccountDetails.copy(
                                    accountNickName = currentState().paymentMethodState.bankAccountDetails.accountNickName.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.enter_bank_account_name_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                isValid
            }

            PaymentMethodType.Upi -> {
                var isValid = true
                if (!validatorManager.shouldNotBlank(currentState().paymentMethodState.upiDetails.upiProvider.text)) {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                upiDetails = currentState().paymentMethodState.upiDetails.copy(
                                    upiProvider = currentState().paymentMethodState.upiDetails.upiProvider.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.upi_provider_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                if (!validatorManager.shouldNotBlank(currentState().paymentMethodState.upiDetails.upiId.text)) {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                upiDetails = currentState().paymentMethodState.upiDetails.copy(
                                    upiId = currentState().paymentMethodState.upiDetails.upiId.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.upi_id_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                isValid
            }

            PaymentMethodType.Wallet -> {
                var isValid = true
                if (!validatorManager.shouldNotBlank(currentState().paymentMethodState.walletDetails.walletProvider.text)) {
                    setState {
                        copy(
                            paymentMethodState = currentState().paymentMethodState.copy(
                                walletDetails = currentState().paymentMethodState.walletDetails.copy(
                                    walletProvider = currentState().paymentMethodState.walletDetails.walletProvider.copy(
                                        errorMessage = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.wallet_provider_empty_error
                                        )
                                    )
                                )
                            )
                        )
                    }
                    isValid = false
                }
                isValid
            }

            else -> true
        }
    }

    private fun fetchPaymentMethodDetails(paymentMethodId: String) {
        setState {
            copy(
                isLoading = true,
                errorMessage = null
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = getPaymentMethodUseCase(paymentMethodId)) {
                is Resource.Success -> {
                    val paymentMethod = result.data
                    val paymentMethodType = getPaymentType(paymentMethod.type)
                    setState {
                        copy(
                            isLoading = false,
                            isLoadingDialog = false,
                            paymentMethodState = currentState().paymentMethodState.copy(
                                type = paymentMethodType,
                                cardDetails = paymentMethod.cardPaymentMethod
                                    ?: currentState().paymentMethodState.cardDetails,
                                bankAccountDetails = paymentMethod.bankPaymentMethod
                                    ?: currentState().paymentMethodState.bankAccountDetails,
                                upiDetails = paymentMethod.upiPaymentMethod
                                    ?: currentState().paymentMethodState.upiDetails,
                                walletDetails = paymentMethod.walletPaymentMethod
                                    ?: currentState().paymentMethodState.walletDetails
                            )
                        )
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.payment_method_detail_failed
                            )
                        )
                    }
                }

                else -> {
                    setState { copy(isLoading = false) }
                }
            }
        }
    }

    private fun createOrUpdatePaymentMethod() {
        setState {
            copy(
                isLoadingDialog = true
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            val result = if (currentState().paymentMethodState.id.isEmpty()) {
                createPaymentMethodUseCase(
                    name = currentState().paymentMethodState.type.name,
                    type = currentState().paymentMethodState.type.type,
                    cardDetails = currentState().paymentMethodState.cardDetails,
                    bankAccountDetails = currentState().paymentMethodState.bankAccountDetails,
                    upiDetails = currentState().paymentMethodState.upiDetails,
                    walletDetails = currentState().paymentMethodState.walletDetails
                )
            } else {
                updatePaymentMethodUseCase(
                    paymentMethodId = currentState().paymentMethodState.id,
                    name = currentState().paymentMethodState.type.name,
                    type = currentState().paymentMethodState.type.type,
                    cardDetails = currentState().paymentMethodState.cardDetails,
                    bankAccountDetails = currentState().paymentMethodState.bankAccountDetails,
                    upiDetails = currentState().paymentMethodState.upiDetails,
                    walletDetails = currentState().paymentMethodState.walletDetails
                )
            }
            when (result) {
                is Resource.Success -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        PaymentMethodCreateEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.payment_method_creation_success.takeIf {
                                    currentState().paymentMethodState.id.isEmpty()
                                } ?: R.string.payment_method_update_success
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(PaymentMethodCreateEditEffect.NavigateBack(true))
                }

                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        PaymentMethodCreateEditEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.payment_method_creation_failed.takeIf {
                                    currentState().paymentMethodState.id.isEmpty()
                                } ?: R.string.payment_method_update_failed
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
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}