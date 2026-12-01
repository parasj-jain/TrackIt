package com.paras.trackit.presentation.transactions.details

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.transaction.DeleteTransactionUseCase
import com.paras.trackit.domain.transaction.FetchTransactionUseCase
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
class TransactionDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchTransactionUseCase: FetchTransactionUseCase = mockk(relaxed = true)
    private val deleteTransactionUseCase: DeleteTransactionUseCase = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: TransactionDetailViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow

        viewModel = TransactionDetailViewModel(
            analyticsTracker,
            fetchTransactionUseCase,
            deleteTransactionUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent updates state on success`() = runTest {
        val transactionId = "tx_123"
        val mockTransaction = TransactionDomainModel(
            id = transactionId,
            merchant = "Amazon",
            amount = FormattedField("₹ 500", 500.0),
            date = FormattedField("Jan 1, 2021", 1600000000L),
            type = "EXPENSE",
            category = CategoryDomainModel(
                "cat_1",
                "Shopping",
                "type",
                null,
                null,
                "500",
                1,
                false
            ),
            paymentMethod = PaymentMethodDomainModel(
                "pm_1",
                "Credit Card",
                "CARD",
                null,
                null,
                null,
                null,
                null
            ),
            tags = emptyList(),
            notes = "Gift",
            icon = null,
            time = "12:00 PM",
            attachments = null,
            currency = "INR",
            toastMessage = "Success"
        )

        coEvery { fetchTransactionUseCase(transactionId) } returns Resource.Success(mockTransaction)

        viewModel.sendIntent(TransactionDetailIntent.LoadData(transactionId))

        assertEventually {
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertFalse(state.isLoadingDialog)
            assertEquals("Amazon", state.merchant)
            assertEquals("Gift", state.notes)
            assertEquals("EXPENSE", state.type)
            assertEquals("Shopping", state.category)
            assertEquals("Credit Card", state.paymentMethod)
            assertTrue(state.state is Resource.Success)
        }
    }

    @Test
    fun `LoadData intent updates error state on failure`() = runTest {
        val transactionId = "tx_123"

        coEvery { fetchTransactionUseCase(transactionId) } returns Resource.Error(
            ErrorResponse(
                error = "Network error"
            )
        )

        viewModel.sendIntent(TransactionDetailIntent.LoadData(transactionId))

        assertEventually {
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertEquals("Network error", state.errorMessage?.formattedValue)
            assertEquals(R.string.error_transaction_load, state.errorMessage?.value)
            assertTrue(state.state is Resource.Error)
        }
    }

    @Test
    fun `DeleteTransaction invokes use case and navigates back on success`() = runTest {
        val transactionId = "tx_123"
        viewModel.sendIntent(TransactionDetailIntent.LoadData(transactionId))

        coEvery { deleteTransactionUseCase(transactionId) } returns Resource.Success(true)

        // Mock success load to get valid state first, though we just need transactionId
        val mockTransaction = mockk<TransactionDomainModel>(relaxed = true)
        coEvery { fetchTransactionUseCase(transactionId) } returns Resource.Success(mockTransaction)

        viewModel.effect.test {
            viewModel.sendIntent(TransactionDetailIntent.DeleteTransaction)

            val effect1 = awaitItem()
            val effect2 = awaitItem()

            assertTrue(effect1 is TransactionDetailEffect.ShowToast)
            assertEquals(
                R.string.transaction_delete_success,
                (effect1 as TransactionDetailEffect.ShowToast).message.value
            )
            assertEquals(ToastType.Success, effect1.toastType)

            assertEquals(TransactionDetailEffect.NavigateBack, effect2)
        }

        assertEventually {
            assertFalse(viewModel.state.value.isLoadingDialog)
            assertTrue(viewModel.state.value.hasChanges)
        }
    }
}
