package com.paras.trackit.presentation.paymentMethods.addUpdate

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.PaymentMethodCard
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.getDisplayNameResId
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import kotlinx.coroutines.flow.collectLatest


@Composable
fun PaymentMethodCreateEditScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    paymentMethodId: String?,
    isEdit: Boolean = false,
    viewModel: PaymentMethodCreateEditViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = if (paymentMethodId != null) AnalyticsScreenNames.EDIT_PAYMENT_METHOD_SCREEN else AnalyticsScreenNames.CREATE_PAYMENT_METHOD_SCREEN,
        screenClass = AnalyticsScreenClasses.PAYMENT_METHOD_CREATE_EDIT_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(PaymentMethodCreateEditIntent.BackClicked)
    }

    LaunchedEffect(paymentMethodId, isEdit) {
        viewModel.sendIntent(
            PaymentMethodCreateEditIntent.LoadData(
                paymentMethodId = paymentMethodId,
                isEdit = isEdit
            )
        )
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is PaymentMethodCreateEditEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }

                is PaymentMethodCreateEditEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", it.hasChanges
                    )
                    navHostController.popBackStack()
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.loading_payment_method_title),
                    subtitle = stringResource(R.string.loading_payment_method_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.error_loading_payment_method_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) }
                ) {
                    viewModel.sendIntent(
                        PaymentMethodCreateEditIntent.LoadData(
                            paymentMethodId,
                            isEdit
                        )
                    )
                }
            } else {
                PaymentMethodCreateEditView(
                    innerPadding = innerPadding,
                    state = state,
                    onBackClicked = {
                        viewModel.sendIntent(PaymentMethodCreateEditIntent.BackClicked)
                    },
                    onSaveClicked = {
                        viewModel.sendIntent(PaymentMethodCreateEditIntent.SavePaymentMethod)
                    },
                    onTypeUpdated = {
                        viewModel.sendIntent(PaymentMethodCreateEditIntent.TypeSelectorClicked)
                    },
                    onCardDetailsUpdated = { cardNickName, cardNumber ->
                        viewModel.sendIntent(
                            PaymentMethodCreateEditIntent.UpdateCardDetails(
                                cardNickName, cardNumber
                            )
                        )
                    },
                    onBankAccountDetailsUpdated = { accountNickName, accountNumber ->
                        viewModel.sendIntent(
                            PaymentMethodCreateEditIntent.UpdateBankAccountDetails(
                                accountNickName, accountNumber
                            )
                        )
                    },
                    onUPIDetailsUpdated = { upiProvider, upiId ->
                        viewModel.sendIntent(
                            PaymentMethodCreateEditIntent.UpdateUPIDetails(
                                upiProvider, upiId
                            )
                        )
                    },
                    onWalletDetailsUpdated = { walletProvider ->
                        viewModel.sendIntent(
                            PaymentMethodCreateEditIntent.UpdateWalletDetails(
                                walletProvider
                            )
                        )
                    }
                )
                ExpenseBottomSheet(
                    showBottomSheet = state.isPaymentTypeSelectorBottomSheetVisible,
                    onDismiss = {
                        viewModel.sendIntent(
                            intent = PaymentMethodCreateEditIntent.DismissPaymentTypeSelectorBottomSheet
                        )
                    }
                ) {
                    DropDownBottomSheetContent(
                        dropDownBottomSheetModel = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.payment_method_types),
                            leftIcon = IconModel(
                                iconResId = R.drawable.ic_close,
                                onClick = {
                                    viewModel.sendIntent(
                                        intent = PaymentMethodCreateEditIntent.DismissPaymentTypeSelectorBottomSheet
                                    )
                                }
                            ),
                            items = state.paymentMethodTypes
                        ),
                        onItemSelected = {
                            viewModel.sendIntent(
                                intent = PaymentMethodCreateEditIntent.TypeUpdated(it)
                            )
                        },
                        onDismiss = {
                            viewModel.sendIntent(
                                intent = PaymentMethodCreateEditIntent.DismissPaymentTypeSelectorBottomSheet
                            )
                        }
                    )
                }
                LoadingDialog(
                    isLoading = state.isLoadingDialog
                )
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun PaymentMethodCreateEditView(
    innerPadding: PaddingValues,
    state: PaymentMethodCreateEditState,
    onBackClicked: () -> Unit,
    onSaveClicked: () -> Unit,
    onTypeUpdated: () -> Unit,
    onCardDetailsUpdated: (String, String) -> Unit,
    onBankAccountDetailsUpdated: (String, String) -> Unit,
    onUPIDetailsUpdated: (String, String) -> Unit,
    onWalletDetailsUpdated: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .imePadding()
    ) {
        // Header
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            ScreenHeaderCompose(
                leftIcon = IconModel(
                    iconResId = R.drawable.ic_close,
                    onClick = onBackClicked
                ),
                title = stringResource(
                    if (state.isEdit) R.string.edit_payment_method else R.string.add_payment_method
                ),
                rightIcons = emptyList()
            )
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Live Card Preview
            PaymentMethodCard(state = state.paymentMethodState)

            // Form Fields Surface
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Payment Method Type Selector Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.type),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.required_star),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .click(onClick = onTypeUpdated),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_card),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = stringResource(state.paymentMethodState.type.getDisplayNameResId()),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    painter = painterResource(R.drawable.ic_keyboard_down),
                                    contentDescription = stringResource(R.string.select_type),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // Type Specific Inputs
                    when (state.paymentMethodState.type) {
                        PaymentMethodType.CreditCard,
                        PaymentMethodType.DebitCard -> {
                            CardPaymentMethodView(
                                cardDetailsModel = state.paymentMethodState.cardDetails,
                                onCardDetailsUpdated = onCardDetailsUpdated
                            )
                        }

                        PaymentMethodType.BankAccount -> {
                            BankAccountPaymentMethodView(
                                bankDetailsModel = state.paymentMethodState.bankAccountDetails,
                                onBankDetailsUpdated = onBankAccountDetailsUpdated
                            )
                        }

                        PaymentMethodType.Upi -> {
                            UPIPaymentMethodView(
                                upiDetailModel = state.paymentMethodState.upiDetails,
                                onUpiDetailsUpdated = onUPIDetailsUpdated
                            )
                        }

                        PaymentMethodType.Wallet -> {
                            WalletPaymentMethodView(
                                walletPaymentMethodDomainModel = state.paymentMethodState.walletDetails,
                                onWalletDetailsUpdate = onWalletDetailsUpdated
                            )
                        }

                        PaymentMethodType.Cash -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                        alpha = 0.5f
                                    )
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.cash_payment_method_helper),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Sticky Bottom Save Button Container
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                ExpenseButton(
                    buttonText = stringResource(R.string.save),
                    buttonType = ExpenseButtonType.Default,
                    enabled = !state.isLoading,
                    isLoading = state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onSaveClicked
                )
            }
        }
    }
}
@Composable
private fun CardPaymentMethodView(
    cardDetailsModel: CardPaymentMethodDomainModel,
    onCardDetailsUpdated: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.card_holder_name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = cardDetailsModel.cardNickName.text,
                onValueChange = {
                    onCardDetailsUpdated(it, cardDetailsModel.cardNumber.text)
                },
                placeholder = stringResource(R.string.enter_card_holder_name),
                isError = cardDetailsModel.cardNickName.errorMessage != null,
                error = cardDetailsModel.cardNickName.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: cardDetailsModel.cardNickName.errorMessage?.value?.takeIf { it > 0 }?.let {
                        stringResource(it)
                    }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.card_last_4_digits),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = cardDetailsModel.cardNumber.text,
                onValueChange = {
                    val capped = it.filter { char -> char.isDigit() }.take(4)
                    onCardDetailsUpdated(cardDetailsModel.cardNickName.text, capped)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = stringResource(R.string.enter_card_last_4_digits),
                isError = cardDetailsModel.cardNumber.errorMessage != null,
                error = cardDetailsModel.cardNumber.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: cardDetailsModel.cardNumber.errorMessage?.value?.takeIf { it > 0 }?.let {
                        stringResource(it)
                    }
            )
        }
    }
}

@Composable
private fun BankAccountPaymentMethodView(
    bankDetailsModel: BankAccountPaymentMethodDomainModel,
    onBankDetailsUpdated: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.bank_account_name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = bankDetailsModel.accountNickName.text,
                onValueChange = {
                    onBankDetailsUpdated(it, bankDetailsModel.accountNumber.text)
                },
                placeholder = stringResource(R.string.enter_bank_account_name),
                isError = bankDetailsModel.accountNickName.errorMessage != null,
                error = bankDetailsModel.accountNickName.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: bankDetailsModel.accountNickName.errorMessage?.value?.takeIf { it > 0 }
                        ?.let {
                            stringResource(it)
                        }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.bank_account_last_6_digits),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = bankDetailsModel.accountNumber.text,
                onValueChange = {
                    val capped = it.filter { char -> char.isDigit() }.take(6)
                    onBankDetailsUpdated(bankDetailsModel.accountNickName.text, capped)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                placeholder = stringResource(R.string.enter_bank_account_last_6_digits),
                isError = bankDetailsModel.accountNumber.errorMessage != null,
                error = bankDetailsModel.accountNumber.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: bankDetailsModel.accountNumber.errorMessage?.value?.takeIf { it > 0 }?.let {
                        stringResource(it)
                    }
            )
        }
    }
}

@Composable
private fun UPIPaymentMethodView(
    upiDetailModel: UPIPaymentMethodDomainModel,
    onUpiDetailsUpdated: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.upi_provider_name),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = upiDetailModel.upiProvider.text,
                onValueChange = {
                    onUpiDetailsUpdated(it, upiDetailModel.upiId.text)
                },
                placeholder = stringResource(R.string.enter_upi_provider_name),
                isError = upiDetailModel.upiProvider.errorMessage != null,
                error = upiDetailModel.upiProvider.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: upiDetailModel.upiProvider.errorMessage?.value?.takeIf { it > 0 }?.let {
                        stringResource(it)
                    }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.upi_id),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.required_star),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = upiDetailModel.upiId.text,
                onValueChange = {
                    onUpiDetailsUpdated(upiDetailModel.upiProvider.text, it)
                },
                placeholder = stringResource(R.string.enter_upi_id),
                isError = upiDetailModel.upiId.errorMessage != null,
                error = upiDetailModel.upiId.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                    ?: upiDetailModel.upiId.errorMessage?.value?.takeIf { it > 0 }?.let {
                        stringResource(it)
                    }
            )
        }
    }
}

@Composable
private fun WalletPaymentMethodView(
    walletPaymentMethodDomainModel: WalletPaymentMethodDomainModel,
    onWalletDetailsUpdate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.wallet_provider_name),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.required_star),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = walletPaymentMethodDomainModel.walletProvider.text,
            onValueChange = {
                onWalletDetailsUpdate(it)
            },
            placeholder = stringResource(R.string.enter_wallet_provider_name),
            isError = walletPaymentMethodDomainModel.walletProvider.errorMessage != null,
            error = walletPaymentMethodDomainModel.walletProvider.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: walletPaymentMethodDomainModel.walletProvider.errorMessage?.value?.takeIf { it > 0 }
                    ?.let {
                        stringResource(it)
                    }
        )
    }
}