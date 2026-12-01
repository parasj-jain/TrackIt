package com.paras.trackit.presentation.paymentMethods.listing

import app.cash.turbine.test
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.paymentMethods.FetchPaymentMethodListUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentMethodListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchPaymentMethodListUseCase: FetchPaymentMethodListUseCase = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: PaymentMethodListViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel =
            PaymentMethodListViewModel(
                analyticsTracker,
                fetchPaymentMethodListUseCase,
                networkConnectivityObserver
            )
    }

    @Test
    fun `LoadPaymentMethods intent loads payment methods on success`() = runTest {
        val list = listOf(
            PaymentMethodDomainModel(
                id = "pm1",
                name = "Credit Card",
                type = "CREDIT_CARD",
                iconUrl = null,
                cardPaymentMethod = CardPaymentMethodDomainModel(
                    InputFieldState("1234"),
                    cardNickName = InputFieldState("My Card")
                )
            )
        )

        val result = listOf(
            PaymentMethodState(
                id = "pm1",
                type = PaymentMethodType.CreditCard,
                cardDetails = CardPaymentMethodDomainModel(
                    InputFieldState("1234"),
                    cardNickName = InputFieldState("My Card")
                )
            )
        )

        coEvery { fetchPaymentMethodListUseCase() } returns Resource.Success(list)

        viewModel.sendIntent(PaymentMethodListIntent.LoadData)

        assertEventually {
            assertEquals(result, viewModel.state.value.paymentMethods)
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(null, viewModel.state.value.errorMessage)
        }
    }

    @Test
    fun `LoadPaymentMethods intent sets error state on failure`() = runTest {
        coEvery { fetchPaymentMethodListUseCase() } returns Resource.Error(ErrorResponse(error = "Failed to load payment methods"))

        viewModel.sendIntent(PaymentMethodListIntent.LoadData)

        assertEventually {
            assertEquals(
                "Failed to load payment methods",
                viewModel.state.value.errorMessage?.formattedValue
            )
        }
    }

    @Test
    fun `Navigation intents emit expected effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(PaymentMethodListIntent.AddPaymentMethodClicked)
            assertEquals(PaymentMethodListEffect.NavigateToAddPaymentMethodScreen, awaitItem())

            viewModel.sendIntent(PaymentMethodListIntent.BackPressClicked)
            assertEquals(PaymentMethodListEffect.NavigateBack, awaitItem())

            viewModel.sendIntent(
                PaymentMethodListIntent.PaymentMethodClicked(
                    "pm1"
                )
            )
            val effect = awaitItem()
            assertTrue(effect is PaymentMethodListEffect.NavigateToPaymentMethodDetail)
            assertEquals(
                "pm1",
                (effect as PaymentMethodListEffect.NavigateToPaymentMethodDetail).paymentMethodId
            )
        }
    }
}
