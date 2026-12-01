package com.paras.trackit.presentation.paymentMethods.details

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.paymentMethods.DeletePaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.GetPaymentMethodUseCase
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentMethodDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val getPaymentMethodUseCase: GetPaymentMethodUseCase = mockk()
    private val fetchAllTransactionsUseCase: FetchAllTransactionsUseCase = mockk()
    private val deletePaymentMethodUseCase: DeletePaymentMethodUseCase = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: PaymentMethodDetailViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        every {
            fetchAllTransactionsUseCase(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns emptyFlow()

        viewModel = PaymentMethodDetailViewModel(
            analyticsTracker,
            getPaymentMethodUseCase,
            fetchAllTransactionsUseCase,
            deletePaymentMethodUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent updates state with payment method details on success`() = runTest {
        val paymentMethodId = "pm1"
        val mockData = PaymentMethodDomainModel(
            id = paymentMethodId,
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            cardPaymentMethod = null,
            bankPaymentMethod = null,
            upiPaymentMethod = null,
            walletPaymentMethod = null
        )

        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Success(mockData)

        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))

        assertEventually {
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRefreshing)
            assertEquals(paymentMethodId, viewModel.state.value.paymentMethodId)
            assertEquals(paymentMethodId, viewModel.state.value.paymentMethodState.id)
            assertTrue(viewModel.state.value.state is Resource.Success)
        }
    }

    @Test
    fun `LoadData intent updates state with error on failure`() = runTest {
        val paymentMethodId = "pm1"

        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Error(
            ErrorResponse(
                error = "Failed"
            )
        )

        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))

        assertEventually {
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isRefreshing)
            assertTrue(viewModel.state.value.state is Resource.Error)
            assertEquals("Failed", viewModel.state.value.errorMessage?.formattedValue)
            assertEquals(
                R.string.error_loading_payment_methods_subtitle,
                viewModel.state.value.errorMessage?.value
            )
        }
    }

    @Test
    fun `OnDeleteClicked sets showDeleteConfirmationBottomSheet to true`() = runTest {
        viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteClicked)

        assertEventually {
            assertTrue(viewModel.state.value.showDeleteConfirmationBottomSheet)
        }
    }

    @Test
    fun `OnDismissDeleteConfirmation sets showDeleteConfirmationBottomSheet to false`() = runTest {
        viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteClicked)

        assertEventually {
            assertTrue(viewModel.state.value.showDeleteConfirmationBottomSheet)
        }

        viewModel.sendIntent(PaymentMethodDetailIntent.OnDismissDeleteConfirmation)

        assertEventually {
            assertFalse(viewModel.state.value.showDeleteConfirmationBottomSheet)
        }
    }

    @Test
    fun `OnDeleteConfirmedClick deletes payment method and navigates back on success`() = runTest {
        val paymentMethodId = "pm1"
        val mockData = PaymentMethodDomainModel(
            id = paymentMethodId,
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            cardPaymentMethod = null,
            bankPaymentMethod = null,
            upiPaymentMethod = null,
            walletPaymentMethod = null
        )

        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Success(mockData)
        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))

        coEvery { deletePaymentMethodUseCase(paymentMethodId) } returns Resource.Success("Deleted")

        viewModel.effect.test {
            viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteConfirmedClick)

            val effect1 = awaitItem()
            val effect2 = awaitItem()

            assertTrue(effect1 is PaymentMethodDetailEffect.ShowToast)
            assertEquals(
                R.string.payment_method_deleted_success,
                (effect1 as PaymentMethodDetailEffect.ShowToast).message.value
            )
            assertEquals(ToastType.Success, effect1.toastType)

            assertTrue(effect2 is PaymentMethodDetailEffect.NavigateBack)
            assertTrue((effect2 as PaymentMethodDetailEffect.NavigateBack).hasChanges)
        }
    }

    @Test
    fun `OnDeleteConfirmedClick shows error toast on failure`() = runTest {
        val paymentMethodId = "pm1"
        val mockData = PaymentMethodDomainModel(
            id = paymentMethodId,
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            cardPaymentMethod = null,
            bankPaymentMethod = null,
            upiPaymentMethod = null,
            walletPaymentMethod = null
        )

        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Success(mockData)
        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))

        coEvery { deletePaymentMethodUseCase(paymentMethodId) } returns Resource.Error(
            ErrorResponse(
                error = "Delete failed"
            )
        )

        viewModel.effect.test {
            viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteConfirmedClick)

            val effect1 = awaitItem()

            assertTrue(effect1 is PaymentMethodDetailEffect.ShowToast)
            assertEquals(
                "Delete failed",
                (effect1 as PaymentMethodDetailEffect.ShowToast).message.formattedValue
            )
            assertEquals(ToastType.Error, effect1.toastType)
        }
    }

    @Test
    fun `Network state change triggers reload if previous state is not success`() = runTest {
        val paymentMethodId = "pm1"

        // Initial load fails
        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Error(
            ErrorResponse(
                error = "Failed"
            )
        )
        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))

        // Network becomes available, triggers reload which now succeeds
        val mockData = PaymentMethodDomainModel(
            id = paymentMethodId,
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            cardPaymentMethod = null,
            bankPaymentMethod = null,
            upiPaymentMethod = null,
            walletPaymentMethod = null
        )
        coEvery { getPaymentMethodUseCase(paymentMethodId) } returns Resource.Success(mockData)

        networkStateFlow.value = NetworkState.Available()

        assertEventually {
            assertTrue(viewModel.state.value.state is Resource.Success)
        }
    }
}
