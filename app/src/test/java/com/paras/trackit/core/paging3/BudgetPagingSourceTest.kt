package com.paras.trackit.core.paging3

import androidx.paging.PagingSource
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.data.models.BudgetResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetPagingSourceTest {

    private val apiEndPoint: ApiEndPoint = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)

    @Test
    fun `load returns Page on successful api call`() = runTest {
        val budgetItem = BudgetResponseModel(
            id = "b1",
            name = "Groceries",
            category = null,
            icon = "icon",
            amount = 500.0,
            spent = 200.0,
            remaining = 300.0,
            percentUsed = 40.0,
            isExceeded = false,
            startDate = 1000L,
            endDate = 2000L
        )
        val response = ApiResponse<List<BudgetResponseModel>, Any>(
            success = true,
            message = "Success",
            data = listOf(budgetItem),
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchPreviousBudgets(offset = 0, limit = 10) } returns response

        val pagingSource = BudgetPagingSource(apiEndPoint, formatterManager)
        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals("b1", page.data[0].id)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `load returns Error on exception`() = runTest {
        val exception = RuntimeException("Network error")
        coEvery { apiEndPoint.fetchPreviousBudgets(any(), any()) } throws exception

        val pagingSource = BudgetPagingSource(apiEndPoint, formatterManager)
        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = 1,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(exception, (result as PagingSource.LoadResult.Error).throwable)
    }
}
