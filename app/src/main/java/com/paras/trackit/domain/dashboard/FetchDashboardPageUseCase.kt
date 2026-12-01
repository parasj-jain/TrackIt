package com.paras.trackit.domain.dashboard

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.repositories.PageRepository
import javax.inject.Inject

class FetchDashboardPageUseCase @Inject constructor(
    private val pageRepository: PageRepository
) {

    suspend fun invoke() : Resource<DashboardPageDomainModel?> {
        return pageRepository.fetchDashboardPage()
    }
}