package com.paras.trackit.domain.users

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.UserDomainModel
import com.paras.trackit.domain.models.UserPreferencesDomainModel
import com.paras.trackit.domain.repositories.UserRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserUseCasesTest {

    private val userRepository: UserRepository = mockk()

    @Test
    fun `FetchProfileUseCase calls repository getProfile`() = runTest {
        val expectedModel = UserDomainModel(
            id = "user123",
            name = "Paras Jain",
            email = "paras@example.com",
            avatarUrl = null,
            isEmailVerified = true,
            role = "USER",
            preferences = UserPreferencesDomainModel(
                currency = "USD",
                timezone = "UTC",
                language = "en",
                dateFormat = "yyyy-MM-dd",
                defaultTransactionType = "Expense",
                defaultCategoryId = null,
                defaultPaymentMethodId = null
            )
        )
        coEvery { userRepository.getProfile() } returns Resource.Success(expectedModel)

        val useCase = FetchProfileUseCase(userRepository)
        val result = useCase()

        assertTrue(result is Resource.Success)
        assertEquals(expectedModel, (result as Resource.Success).data)
        coVerify(exactly = 1) { userRepository.getProfile() }
    }

    @Test
    fun `UpdatePreferenceUseCase calls repository updatePreference`() = runTest {
        coEvery {
            userRepository.updatePreference(
                "USD", "UTC", "en", "yyyy-MM-dd", "Expense", "cat1", "pm1"
            )
        } returns Resource.Success(Unit)

        val useCase = UpdatePreferenceUseCase(userRepository)
        val result = useCase(
            currency = "USD",
            timezone = "UTC",
            language = "en",
            dateFormat = "yyyy-MM-dd",
            defaultTransactionType = "Expense",
            defaultCategoryId = "cat1",
            defaultPaymentMethodId = "pm1"
        )

        assertTrue(result is Resource.Success)
        coVerify(exactly = 1) {
            userRepository.updatePreference(
                "USD", "UTC", "en", "yyyy-MM-dd", "Expense", "cat1", "pm1"
            )
        }
    }
}
