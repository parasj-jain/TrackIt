package com.paras.trackit.core.paging3

import androidx.paging.PagingSource
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.data.models.Meta
import com.paras.trackit.data.models.TransactionResponseModel
import com.paras.trackit.data.models.toTransactionDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionPagingSourceTest {

    private val apiEndPoint: ApiEndPoint = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)

    private lateinit var pagingSource: TransactionPagingSource

    @Before
    fun setUp() {
        // We mock the extension function if we want to avoid creating deeply nested response objects,
        // but creating standard objects is also fine. We will create mock objects and mock the extension.
        mockkStatic("com.paras.trackit.data.models.TransactionResponsesKt")

        pagingSource = TransactionPagingSource(
            apiEndPoint = apiEndPoint,
            formatterManager = formatterManager,
            from = null,
            to = null,
            minAmount = null,
            maxAmount = null,
            type = null,
            categories = listOf(),
            paymentMethods = listOf(),
            tags = listOf()
        )
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `load returns Page on successful fetch`() = runTest {
        val mockTransactionResponse = mockk<TransactionResponseModel>()
        val mockDomainModel = mockk<TransactionDomainModel>()

        every { mockTransactionResponse.toTransactionDomainModel(formatterManager) } returns mockDomainModel

        val apiResponse = ApiResponse<List<TransactionResponseModel>, Meta>(
            success = true,
            message = "Success",
            data = listOf(mockTransactionResponse, mockTransactionResponse),
            error = null,
            meta = null
        )

        coEvery {
            apiEndPoint.fetchTransactions(
                from = null,
                to = null,
                minAmount = null,
                maxAmount = null,
                selectedTypes = null,
                selectedPaymentMethods = null,
                selectedCategoryIds = null,
                tags = null,
                query = null,
                offset = 0,
                limit = 10
            )
        } returns apiResponse

        val expectedResult = PagingSource.LoadResult.Page(
            data = listOf(mockDomainModel, mockDomainModel),
            prevKey = null,
            nextKey = 2
        )

        val actualResult = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertEquals(expectedResult, actualResult)
    }

    @Test
    fun `load returns nextKey null when data is empty`() = runTest {
        val apiResponse = ApiResponse<List<TransactionResponseModel>, Meta>(
            success = true,
            message = "Success",
            data = emptyList(),
            error = null,
            meta = null
        )

        coEvery {
            apiEndPoint.fetchTransactions(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                10,
                10
            )
        } returns apiResponse

        val actualResult = pagingSource.load(
            PagingSource.LoadParams.Append(
                key = 2,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        val expectedResult = PagingSource.LoadResult.Page(
            data = emptyList<TransactionDomainModel>(),
            prevKey = 1,
            nextKey = null
        )

        assertEquals(expectedResult, actualResult)
    }

    @Test
    fun `load returns Error when exception is thrown`() = runTest {
        val exception = IOException("Network Error")

        coEvery {
            apiEndPoint.fetchTransactions(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } throws exception

        val actualResult = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(actualResult is PagingSource.LoadResult.Error)
        assertEquals(exception, (actualResult as PagingSource.LoadResult.Error).throwable)
    }
}
