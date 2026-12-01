package com.paras.trackit.core.paging3

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.data.models.toTransactionDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import timber.log.Timber

class TransactionPagingSource(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager,
    private val from: Long?,
    private val to: Long?,
    private val minAmount: Double?,
    private val maxAmount: Double?,
    private val type: String?,
    private val categories: List<String>,
    private val paymentMethods: List<String>,
    private val tags: List<String>,
    private val query: String? = null
) : PagingSource<Int, TransactionDomainModel>() {
    override fun getRefreshKey(state: PagingState<Int, TransactionDomainModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TransactionDomainModel> {
        return try {
            val page = params.key ?: 1
            Timber.d("Loading transactions page: %d", page)
            val response = apiEndPoint.fetchTransactions(
                from = from,
                to = to,
                minAmount = minAmount,
                maxAmount = maxAmount,
                selectedTypes = type,
                selectedPaymentMethods = paymentMethods.takeIf { it.isNotEmpty() }
                    ?.joinToString(","),
                selectedCategoryIds = categories.takeIf { it.isNotEmpty() }?.joinToString(","),
                tags = tags.takeIf { it.isNotEmpty() }?.joinToString(","),
                query = query,
                offset = (page - 1) * 10,
                limit = 10
            )

            LoadResult.Page(
                data = response.data?.map { it.toTransactionDomainModel(formatterManager) }
                    ?: emptyList(),
                prevKey = if (page == 1) null else page.minus(1),
                nextKey = if (response.data?.isNotEmpty() == true) page.plus(1) else null,
            )
        } catch (e: Exception) {
            Timber.e(e, "Error loading transactions page")
            LoadResult.Error(e)
        }
    }
}