package com.paras.trackit.domain.dashboard

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.repositories.PageRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DashboardUseCasesTest {

    private val pageRepository: PageRepository = mockk()
    private lateinit var fetchDashboardPageUseCase: FetchDashboardPageUseCase

    @Before
    fun setUp() {
        fetchDashboardPageUseCase = FetchDashboardPageUseCase(pageRepository)
    }

    @Test
    fun `FetchDashboardPageUseCase delegates to pageRepository`() = runTest {
        val expected = Resource.Success<DashboardPageDomainModel?>(null)
        coEvery { pageRepository.fetchDashboardPage() } returns expected

        val result = fetchDashboardPageUseCase.invoke()

        assertEquals(expected, result)
        coVerify(exactly = 1) { pageRepository.fetchDashboardPage() }
    }
}
