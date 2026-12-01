package com.paras.trackit.core.paging3

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.data.models.toBudgetDomainModel
import com.paras.trackit.domain.models.BudgetDomainModel

class BudgetPagingSource(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager,
) : PagingSource<Int, BudgetDomainModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, BudgetDomainModel> {
        return try {
            val page = params.key ?: 1
            val response = apiEndPoint.fetchPreviousBudgets(
                offset = (page - 1) * 10,
                limit = 10
            )

            LoadResult.Page(
                data = response.data?.map { it.toBudgetDomainModel(formatterManager) }
                    ?: emptyList(),
                prevKey = if (page == 1) null else page.minus(1),
                nextKey = if (response.data?.isNotEmpty() == true) page.plus(1) else null,
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, BudgetDomainModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

}