package com.paras.trackit.presentation.paymentMethods.listing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.PaymentMethodCard
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.navigation.Route
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PaymentMethodListScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: PaymentMethodListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.PAYMENT_METHOD_LIST_SCREEN,
        screenClass = AnalyticsScreenClasses.PAYMENT_METHOD_LIST_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(PaymentMethodListIntent.BackPressClicked)
    }

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(PaymentMethodListIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(PaymentMethodListIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(PaymentMethodListIntent.LoadData)
        viewModel.effect.collect { effect ->
            when (effect) {
                is PaymentMethodListEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }

                is PaymentMethodListEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is PaymentMethodListEffect.NavigateToPaymentMethodDetail -> {
                    navHostController.navigate(
                        Route.PaymentMethodDetail.route
                            .replace("{paymentMethodId}", effect.paymentMethodId)
                    )
                }

                is PaymentMethodListEffect.NavigateToAddPaymentMethodScreen -> {
                    navHostController.navigate(Route.CreatePaymentMethod.route)
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            PaymentMethodListView(
                innerPadding = innerPadding,
                state = state,
                onBackPressed = { viewModel.sendIntent(PaymentMethodListIntent.BackPressClicked) },
                onAddPaymentMethod = { viewModel.sendIntent(PaymentMethodListIntent.AddPaymentMethodClicked) },
                onPaymentMethodClicked = { id ->
                    viewModel.sendIntent(PaymentMethodListIntent.PaymentMethodClicked(id))
                },
                onRefresh = { viewModel.sendIntent(PaymentMethodListIntent.Refresh) },
                onRetry = { viewModel.sendIntent(PaymentMethodListIntent.LoadData) },
            )
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun PaymentMethodListView(
    innerPadding: PaddingValues,
    state: PaymentMethodListState,
    onBackPressed: () -> Unit,
    onAddPaymentMethod: () -> Unit,
    onPaymentMethodClicked: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackPressed
            ),
            title = stringResource(R.string.payment_methods),
            rightIcons = listOf(
                IconModel(
                    iconResId = R.drawable.ic_add,
                    onClick = onAddPaymentMethod
                )
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            LoadingCompose(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                title = stringResource(R.string.loading_payment_methods_title),
                subtitle = stringResource(R.string.loading_payment_methods_subtitle)
            )
        } else if (state.errorMessage != null) {
            ErrorCompose(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                title = stringResource(R.string.error_loading_payment_methods_title),
                subtitle = state.errorMessage.formattedValue.takeIf { it.isNotEmpty() }
                    ?: state.errorMessage.value?.takeIf { it > 0 }?.let { stringResource(it) },
                onRetry = onRetry
            )
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (state.paymentMethods.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.size(80.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_wallet),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.empty_payment_methods_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.empty_payment_methods_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = state.paymentMethods,
                            key = { it.id }
                        ) { paymentMethod ->
                            PaymentMethodCard(
                                state = paymentMethod,
                                onClick = { id ->
                                    onPaymentMethodClicked(id)
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonText = stringResource(R.string.add_payment_method),
                buttonType = ExpenseButtonType.Default,
                onClick = onAddPaymentMethod
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun PaymentMethodListViewPopulatedPreview() {
    PaymentMethodListView(
        innerPadding = PaddingValues(0.dp),
        state = PaymentMethodListState(
            paymentMethods = listOf(
                PaymentMethodState(
                    id = "1",
                    type = PaymentMethodType.CreditCard,
                    cardDetails = CardPaymentMethodDomainModel(
                        cardNickName = InputFieldState(text = "HDFC Credit Card"),
                        cardNumber = InputFieldState(text = "1234")
                    )
                ),
                PaymentMethodState(
                    id = "2",
                    type = PaymentMethodType.BankAccount,
                    bankAccountDetails = BankAccountPaymentMethodDomainModel(
                        accountNickName = InputFieldState(text = "HDFC Bank Account"),
                        accountNumber = InputFieldState(text = "123456")
                    )
                )
            )
        ),
        onBackPressed = {},
        onAddPaymentMethod = {},
        onPaymentMethodClicked = {},
        onRefresh = {},
        onRetry = {}
    )
}

@Composable
@Preview(showBackground = true)
private fun PaymentMethodListViewEmptyPreview() {
    PaymentMethodListView(
        innerPadding = PaddingValues(0.dp),
        state = PaymentMethodListState(paymentMethods = emptyList()),
        onBackPressed = {},
        onAddPaymentMethod = {},
        onPaymentMethodClicked = {},
        onRefresh = {},
        onRetry = {}
    )
}

@Composable
@Preview(showBackground = true)
private fun PaymentMethodListViewLoadingPreview() {
    PaymentMethodListView(
        innerPadding = PaddingValues(0.dp),
        state = PaymentMethodListState(isLoading = true),
        onBackPressed = {},
        onAddPaymentMethod = {},
        onPaymentMethodClicked = {},
        onRefresh = {},
        onRetry = {}
    )
}
