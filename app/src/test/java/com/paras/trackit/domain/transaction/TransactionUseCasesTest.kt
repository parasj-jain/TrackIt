package com.paras.trackit.domain.transaction

import androidx.paging.PagingData
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionAddPageDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.repositories.PageRepository
import com.paras.trackit.domain.repositories.TransactionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TransactionUseCasesTest {

    private val transactionRepository: TransactionRepository = mockk()
    private val pageRepository: PageRepository = mockk()

    private lateinit var createTransactionUseCase: CreateTransactionUseCase
    private lateinit var deleteTransactionUseCase: DeleteTransactionUseCase
    private lateinit var fetchAllTransactionsUseCase: FetchAllTransactionsUseCase
    private lateinit var fetchTransactionAddPageUseCase: FetchTransactionAddPageUseCase
    private lateinit var fetchTransactionUseCase: FetchTransactionUseCase
    private lateinit var loadTransactionFilterUseCase: LoadTransactionFilterUseCase

    @Before
    fun setUp() {
        createTransactionUseCase = CreateTransactionUseCase(transactionRepository)
        deleteTransactionUseCase = DeleteTransactionUseCase(transactionRepository)
        fetchAllTransactionsUseCase = FetchAllTransactionsUseCase(transactionRepository)
        fetchTransactionAddPageUseCase = FetchTransactionAddPageUseCase(pageRepository)
        fetchTransactionUseCase = FetchTransactionUseCase(transactionRepository)
        loadTransactionFilterUseCase = LoadTransactionFilterUseCase(transactionRepository)
    }

    @Test
    fun `CreateTransactionUseCase delegates to transactionRepository`() = runTest {
        val expected: Resource<String?> = Resource.Success("Transaction Created")
        coEvery {
            transactionRepository.createTransaction(
                amount = "100",
                categoryId = "cat_1",
                type = "EXPENSE",
                date = 1000L,
                currency = "USD",
                paymentMethod = "pm_1",
                tags = listOf("tag_1"),
                details = "Dinner",
                merchantName = "Restaurant"
            )
        } returns expected

        val result = createTransactionUseCase.invoke(
            amount = "100",
            categoryId = "cat_1",
            type = "EXPENSE",
            date = 1000L,
            currency = "USD",
            paymentMethod = "pm_1",
            tags = listOf("tag_1"),
            details = "Dinner",
            merchantName = "Restaurant"
        )

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            transactionRepository.createTransaction(
                amount = "100",
                categoryId = "cat_1",
                type = "EXPENSE",
                date = 1000L,
                currency = "USD",
                paymentMethod = "pm_1",
                tags = listOf("tag_1"),
                details = "Dinner",
                merchantName = "Restaurant"
            )
        }
    }

    @Test
    fun `DeleteTransactionUseCase delegates to transactionRepository`() = runTest {
        val expected = Resource.Success(true)
        coEvery { transactionRepository.deleteTransaction("tx_1") } returns expected

        val result = deleteTransactionUseCase("tx_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { transactionRepository.deleteTransaction("tx_1") }
    }

    @Test
    fun `FetchAllTransactionsUseCase delegates to transactionRepository`() {
        val pagingData = PagingData.empty<TransactionDomainModel>()
        val flow = flowOf(pagingData)
        every {
            transactionRepository.fetchTransactions(
                from = 1L,
                to = 2L,
                minAmount = 10.0,
                maxAmount = 100.0,
                type = "EXPENSE",
                categories = listOf("cat_1"),
                paymentMethods = listOf("pm_1"),
                tags = listOf("tag_1"),
                query = "test"
            )
        } returns flow

        val result = fetchAllTransactionsUseCase(
            from = 1L,
            to = 2L,
            minAmount = 10.0,
            maxAmount = 100.0,
            type = "EXPENSE",
            categories = listOf("cat_1"),
            paymentMethods = listOf("pm_1"),
            tags = listOf("tag_1"),
            query = "test"
        )

        assertEquals(flow, result)
        verify(exactly = 1) {
            transactionRepository.fetchTransactions(
                from = 1L,
                to = 2L,
                minAmount = 10.0,
                maxAmount = 100.0,
                type = "EXPENSE",
                categories = listOf("cat_1"),
                paymentMethods = listOf("pm_1"),
                tags = listOf("tag_1"),
                query = "test"
            )
        }
    }

    @Test
    fun `FetchTransactionAddPageUseCase delegates to pageRepository`() = runTest {
        val expected = Resource.Success<TransactionAddPageDomainModel?>(null)
        coEvery { pageRepository.fetchTransactionAddPage() } returns expected

        val result = fetchTransactionAddPageUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { pageRepository.fetchTransactionAddPage() }
    }

    @Test
    fun `FetchTransactionUseCase delegates to transactionRepository`() = runTest {
        val expected = Resource.Success<TransactionDomainModel?>(null)
        coEvery { transactionRepository.fetchTransaction("tx_1") } returns expected

        val result = fetchTransactionUseCase("tx_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { transactionRepository.fetchTransaction("tx_1") }
    }

    @Test
    fun `LoadTransactionFilterUseCase delegates to transactionRepository`() = runTest {
        val expected = Resource.Success<FilterDomainModel?>(null)
        coEvery { transactionRepository.loadTransactionFilters() } returns expected

        val result = loadTransactionFilterUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { transactionRepository.loadTransactionFilters() }
    }
}
