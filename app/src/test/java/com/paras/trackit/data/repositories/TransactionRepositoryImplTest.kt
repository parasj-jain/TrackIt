package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.data.models.CategoryResponseModel
import com.paras.trackit.data.models.CreateTransactionResponse
import com.paras.trackit.data.models.FilterResponseModel
import com.paras.trackit.data.models.PaymentMethodResponseModel
import com.paras.trackit.data.models.TransactionResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TransactionRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var formatterManager: FormatterManager
    private lateinit var transactionRepository: TransactionRepositoryImpl

    @Before
    fun setup() {
        apiEndPoint = mockk()
        formatterManager = mockk(relaxed = true)
        transactionRepository = TransactionRepositoryImpl.getInstance(
            apiEndPoint,
            formatterManager
        ) as TransactionRepositoryImpl
    }

    @Test
    fun `createTransaction returns success`() = runTest {
        val mockResponse = ApiResponse<CreateTransactionResponse, Any>(
            success = true,
            data = CreateTransactionResponse(id = "1", amount = "100", type = "EXPENSE"),
            message = "Transaction created",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.createTransaction(any()) } returns mockResponse

        val result = transactionRepository.createTransaction(
            amount = "100",
            categoryId = "cat1",
            type = "EXPENSE",
            date = 123456789L,
            currency = "USD",
            paymentMethod = "pm1",
            tags = emptyList(),
            details = "detail",
            merchantName = "merchant"
        )
        assertTrue(result is Resource.Success)
        assertEquals("Transaction created", (result as Resource.Success).data)
    }

    @Test
    fun `editTransaction returns success`() = runTest {
        val mockResponse = ApiResponse<CreateTransactionResponse, Any>(
            success = true,
            data = CreateTransactionResponse(id = "1", amount = "100", type = "EXPENSE"),
            message = "Transaction updated",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.updateTransaction(any(), any()) } returns mockResponse

        val result = transactionRepository.editTransaction(
            transactionId = "1",
            amount = "100",
            categoryId = "cat1",
            type = "EXPENSE",
            date = 123456789L,
            currency = "USD",
            paymentMethod = "pm1",
            tags = emptyList(),
            details = "detail",
            merchantName = "merchant"
        )
        assertTrue(result is Resource.Success)
        assertEquals("Transaction updated", (result as Resource.Success).data)
    }

    @Test
    fun `deleteTransaction returns success`() = runTest {
        val mockResponse = ApiResponse<Any, Any>(
            success = true,
            data = null,
            message = "Transaction deleted",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.deleteTransaction(any()) } returns mockResponse

        val result = transactionRepository.deleteTransaction("1")
        assertTrue(result is Resource.Success)
        assertTrue((result as Resource.Success).data)
    }

    @Test
    fun `loadTransactionFilters returns success`() = runTest {
        val mockResponse = ApiResponse<FilterResponseModel, Any>(
            success = true,
            data = FilterResponseModel(
                limit = 10,
                categories = emptyList(),
                paymentMethods = emptyList(),
                tags = emptyList(),
                type = null,
                from = null,
                to = null,
                minAmount = null,
                maxAmount = null
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchTransactionFilters() } returns mockResponse

        val result = transactionRepository.loadTransactionFilters()
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `fetchTransaction returns success with mapped transaction domain model`() = runTest {
        val txModel = TransactionResponseModel(
            id = "tx1",
            amount = 150.0,
            category = CategoryResponseModel("c1", "Food", "Desc", "EXPENSE", null),
            type = "EXPENSE",
            icon = null,
            header = 1000L,
            occurredAt = 1000L,
            dateLabel = 1000L,
            merchant = "Store",
            notes = null,
            attachments = null,
            tags = emptyList(),
            currency = "USD",
            paymentMethod = PaymentMethodResponseModel(
                "pm1",
                "Card",
                "CREDIT_CARD",
                null,
                emptyMap()
            )
        )

        val mockResponse = ApiResponse<TransactionResponseModel, Any>(
            success = true,
            data = txModel,
            message = "Success",
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchTransaction("tx1") } returns mockResponse

        val result = transactionRepository.fetchTransaction("tx1")

        assertTrue(result is Resource.Success)
        assertEquals("tx1", (result as Resource.Success).data?.id)
    }

    @Test
    fun `fetchTransactions returns PagingData flow`() = runTest {
        val flow = transactionRepository.fetchTransactions(
            null,
            null,
            null,
            null,
            null,
            emptyList(),
            emptyList(),
            emptyList(),
            null
        )
        assertNotNull(flow)
        assertNotNull(flow.first())
    }
}
