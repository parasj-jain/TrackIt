package com.paras.trackit.presentation.transactions.addUpdate

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.TransactionAddPageDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.tags.CreateTagUseCase
import com.paras.trackit.domain.transaction.CreateTransactionUseCase
import com.paras.trackit.domain.transaction.EditTransactionUseCase
import com.paras.trackit.domain.transaction.FetchTransactionAddPageUseCase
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionAddEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val createTransactionUseCase: CreateTransactionUseCase = mockk()
    private val editTransactionUseCase: EditTransactionUseCase = mockk()
    private val fetchTransactionAddPageUseCase: FetchTransactionAddPageUseCase = mockk()
    private val fetchTransactionUseCase: FetchTransactionUseCase = mockk()
    private val createTagUseCase: CreateTagUseCase = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: TransactionAddEditViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())
        viewModel = TransactionAddEditViewModel(
            analyticsTracker,
            createTransactionUseCase,
            editTransactionUseCase,
            fetchTransactionAddPageUseCase,
            fetchTransactionUseCase,
            createTagUseCase,
            formatterManager,
            userPreferencesManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates page data for new transaction`() = runTest {
        val pageData = TransactionAddPageDomainModel(
            categories = listOf(
                DropDownItemModel(
                    id = "c1",
                    header = null,
                    title = "Food",
                    type = "EXPENSE",
                    icon = null,
                    iconText = null,
                    iconPlaceholderResId = R.drawable.ic_category,
                    isSelected = false
                )
            ),
            paymentMethods = listOf(
                DropDownItemModel(
                    id = "p1",
                    header = null,
                    title = "Card",
                    type = "CARD",
                    icon = null,
                    iconText = null,
                    iconPlaceholderResId = R.drawable.ic_card,
                    isSelected = false
                )
            ),
            tags = listOf(
                DropDownItemModel(
                    id = "t1",
                    header = null,
                    title = "Urgent",
                    type = null,
                    icon = null,
                    iconText = null,
                    iconPlaceholderResId = R.drawable.ic_tag,
                    isSelected = false
                )
            )
        )
        coEvery { fetchTransactionAddPageUseCase() } returns Resource.Success(pageData)

        viewModel.sendIntent(TransactionAddEditIntent.LoadData(null))

        assertEventually {
            assertEquals(1, viewModel.state.value.category.entities.size)
            assertEquals(1, viewModel.state.value.paymentMethod.entities.size)
            assertEquals(1, viewModel.state.value.tags.entities.size)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `LoadData with transactionId populates existing transaction details`() = runTest {
        val pageData = TransactionAddPageDomainModel(
            categories = listOf(
                DropDownItemModel(
                    id = "c1",
                    header = null,
                    title = "Food",
                    type = "EXPENSE",
                    icon = null,
                    iconText = null,
                    iconPlaceholderResId = R.drawable.ic_category,
                    isSelected = false
                )
            ),
            paymentMethods = listOf(
                DropDownItemModel(
                    id = "p1",
                    header = "Credit Card",
                    title = "Card",
                    type = "CARD",
                    icon = null,
                    iconText = null,
                    iconPlaceholderResId = R.drawable.ic_card,
                    isSelected = false
                )
            ),
            tags = emptyList()
        )
        val transaction = TransactionDomainModel(
            id = "tx1",
            amount = FormattedField("$50", 50.0),
            category = CategoryDomainModel("c1", "Food", "EXPENSE", null, null, "$50"),
            type = "EXPENSE",
            date = FormattedField("2026-01-01", 0),
            time = "10:00",
            merchant = "Store",
            icon = null,
            notes = "My Note",
            attachments = emptyList(),
            tags = emptyList(),
            currency = "USD",
            paymentMethod = PaymentMethodDomainModel("p1", "Card", "CARD", null),
            toastMessage = "Success"
        )
        coEvery { fetchTransactionAddPageUseCase() } returns Resource.Success(pageData)
        coEvery { fetchTransactionUseCase("tx1") } returns Resource.Success(transaction)

        viewModel.sendIntent(TransactionAddEditIntent.LoadData("tx1"))

        assertEventually {
            assertEquals("Store", viewModel.state.value.merchant.text)
            assertEquals("50.0", viewModel.state.value.amount)
            assertEquals("My Note", viewModel.state.value.details.text)
        }
    }

    @Test
    fun `SetAmount, SetDetails, SetMerchantName update state`() = runTest {
        viewModel.sendIntent(TransactionAddEditIntent.SetAmount("100"))
        viewModel.sendIntent(TransactionAddEditIntent.SetDetails("Groceries"))
        viewModel.sendIntent(TransactionAddEditIntent.SetMerchantName("Supermarket"))

        assertEventually {
            assertEquals("100", viewModel.state.value.amount)
            assertEquals("Groceries", viewModel.state.value.details.text)
            assertEquals("Supermarket", viewModel.state.value.merchant.text)
        }
    }

    @Test
    fun `SetTransactionType updates transaction type`() = runTest {
        viewModel.sendIntent(TransactionAddEditIntent.SetTransactionType(TransactionType.Income))

        assertEventually {
            assertEquals(TransactionType.Income, viewModel.state.value.transactionType)
        }
    }

    @Test
    fun `OnBackClicked emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(TransactionAddEditIntent.OnBackClicked)
            assertEquals(TransactionAddEditEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `CreateCategory and CreatePaymentMethod emit navigation effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(TransactionAddEditIntent.CreateCategory)
            assertEquals(TransactionAddEditEffect.NavigateCreateCategory, awaitItem())

            viewModel.sendIntent(TransactionAddEditIntent.CreatePaymentMethod)
            assertEquals(TransactionAddEditEffect.NavigateCreatePaymentMethod, awaitItem())
        }
    }

//    @Test
//    fun `SaveClicked invokes createTransactionUseCase and navigates back on success`() = runTest {
//        coEvery {
//            createTransactionUseCase.invoke(
//                amount = "100",
//                categoryId = "",
//                type = "EXPENSE",
//                date = 56761649,
//                currency = "USD",
//                paymentMethod = "",
//                tags = emptyList(),
//                details = "Groceries",
//                merchantName = "Store"
//            )
//        } returns Resource.Success("Transaction Created")
//
//        viewModel.sendIntent(TransactionAddEditIntent.SetAmount("100"))
//        viewModel.sendIntent(TransactionAddEditIntent.SetDate(0))
//        viewModel.sendIntent(TransactionAddEditIntent.SetDetails("Groceries"))
//        viewModel.sendIntent(TransactionAddEditIntent.SetMerchantName("Store"))
//
//        viewModel.effect.test {
//            viewModel.sendIntent(TransactionAddEditIntent.SaveClicked)
//
//            val effect1 = awaitItem()
//            val effect2 = awaitItem()
//
//            assertEquals(
//                "Transaction Created",
//                (effect1 as TransactionAddEditEffect.ShowToast).message
//            )
//            assertEquals(TransactionAddEditEffect.NavigateBack, effect2)
//        }
//    }
}
