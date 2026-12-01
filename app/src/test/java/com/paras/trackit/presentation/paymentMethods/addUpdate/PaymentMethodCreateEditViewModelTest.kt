package com.paras.trackit.presentation.paymentMethods.addUpdate

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.managers.ValidatorManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.domain.paymentMethods.CreatePaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.GetPaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.UpdatePaymentMethodUseCase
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentMethodCreateEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val createPaymentMethodUseCase: CreatePaymentMethodUseCase = mockk()
    private val updatePaymentMethodUseCase: UpdatePaymentMethodUseCase = mockk()
    private val getPaymentMethodUseCase: GetPaymentMethodUseCase = mockk()
    private val validatorManager: ValidatorManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: PaymentMethodCreateEditViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel = PaymentMethodCreateEditViewModel(
            analyticsTracker,
            createPaymentMethodUseCase,
            updatePaymentMethodUseCase,
            getPaymentMethodUseCase,
            validatorManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `TypeUpdated updates state type and hides bottom sheet`() = runTest {
        viewModel.sendIntent(PaymentMethodCreateEditIntent.TypeUpdated(PaymentMethodType.CreditCard.type))

        assertEventually {
            assertEquals(
                PaymentMethodType.CreditCard,
                viewModel.state.value.paymentMethodState.type
            )
            assertFalse(viewModel.state.value.isPaymentTypeSelectorBottomSheetVisible)
        }
    }

    @Test
    fun `UpdateCardDetails updates card details in state`() = runTest {
        viewModel.sendIntent(
            PaymentMethodCreateEditIntent.UpdateCardDetails(
                cardNickName = "My Card",
                cardNumber = "1234"
            )
        )

        assertEventually {
            assertEquals(
                "1234",
                viewModel.state.value.paymentMethodState.cardDetails.cardNumber.text
            )
            assertEquals(
                "My Card",
                viewModel.state.value.paymentMethodState.cardDetails.cardNickName.text
            )
        }
    }

    @Test
    fun `UpdateBankAccountDetails updates bank details in state`() = runTest {
        viewModel.sendIntent(
            PaymentMethodCreateEditIntent.UpdateBankAccountDetails(
                accountNickName = "HDFC",
                accountNumber = "123456"
            )
        )

        assertEventually {
            assertEquals(
                "123456",
                viewModel.state.value.paymentMethodState.bankAccountDetails.accountNumber.text
            )
            assertEquals(
                "HDFC",
                viewModel.state.value.paymentMethodState.bankAccountDetails.accountNickName.text
            )
        }
    }

    @Test
    fun `BackClicked emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(PaymentMethodCreateEditIntent.BackClicked)
            assertEquals(PaymentMethodCreateEditEffect.NavigateBack(false), awaitItem())
        }
    }

    @Test
    fun `SavePaymentMethod with valid inputs creates payment method and navigates back`() =
        runTest {
            viewModel.sendIntent(PaymentMethodCreateEditIntent.TypeUpdated(PaymentMethodType.CreditCard.type))
            viewModel.sendIntent(
                PaymentMethodCreateEditIntent.UpdateCardDetails(
                    cardNickName = "My Card",
                    cardNumber = "1234"
                )
            )

            every { validatorManager.shouldNotBlank(any()) } returns true
            every { validatorManager.isValid4Digit(any()) } returns true

            coEvery {
                createPaymentMethodUseCase(
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
                )
            } returns Resource.Success("Created")

            viewModel.effect.test {
                viewModel.sendIntent(PaymentMethodCreateEditIntent.SavePaymentMethod)

                val effect1 = awaitItem()
                val effect2 = awaitItem()

                assertEquals(
                    com.paras.trackit.core.util.EMPTY,
                    (effect1 as PaymentMethodCreateEditEffect.ShowToast).message.formattedValue
                )
                assertEquals(
                    R.string.payment_method_creation_success,
                    effect1.message.value
                )
                assertEquals(PaymentMethodCreateEditEffect.NavigateBack(true), effect2)
            }
        }
}
