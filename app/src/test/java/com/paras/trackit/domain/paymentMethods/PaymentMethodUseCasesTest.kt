package com.paras.trackit.domain.paymentMethods

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PaymentMethodUseCasesTest {

    private val paymentMethodRepository: PaymentMethodRepository = mockk()

    private lateinit var createPaymentMethodUseCase: CreatePaymentMethodUseCase
    private lateinit var deletePaymentMethodUseCase: DeletePaymentMethodUseCase
    private lateinit var fetchPaymentMethodListUseCase: FetchPaymentMethodListUseCase
    private lateinit var getPaymentMethodUseCase: GetPaymentMethodUseCase
    private lateinit var updatePaymentMethodUseCase: UpdatePaymentMethodUseCase

    @Before
    fun setUp() {
        createPaymentMethodUseCase = CreatePaymentMethodUseCase(paymentMethodRepository)
        deletePaymentMethodUseCase = DeletePaymentMethodUseCase(paymentMethodRepository)
        fetchPaymentMethodListUseCase = FetchPaymentMethodListUseCase(paymentMethodRepository)
        getPaymentMethodUseCase = GetPaymentMethodUseCase(paymentMethodRepository)
        updatePaymentMethodUseCase = UpdatePaymentMethodUseCase(paymentMethodRepository)
    }

    @Test
    fun `CreatePaymentMethodUseCase delegates to paymentMethodRepository`() = runTest {
        val expected: Resource<String?> = Resource.Success("Payment method created")
        coEvery {
            paymentMethodRepository.createPaymentMethod(
                name = "Credit Card",
                type = "CARD",
                cardDetails = null,
                bankAccountDetails = null,
                upiDetails = null,
                walletDetails = null
            )
        } returns expected

        val result = createPaymentMethodUseCase(
            name = "Credit Card",
            type = "CARD"
        )

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            paymentMethodRepository.createPaymentMethod(
                name = "Credit Card",
                type = "CARD",
                cardDetails = null,
                bankAccountDetails = null,
                upiDetails = null,
                walletDetails = null
            )
        }
    }

    @Test
    fun `DeletePaymentMethodUseCase delegates to paymentMethodRepository`() = runTest {
        val expected: Resource<Any?> = Resource.Success("Deleted")
        coEvery { paymentMethodRepository.deletePaymentMethod("pm_123") } returns expected

        val result = deletePaymentMethodUseCase("pm_123")

        assertEquals(expected, result)
        coVerify(exactly = 1) { paymentMethodRepository.deletePaymentMethod("pm_123") }
    }

    @Test
    fun `FetchPaymentMethodListUseCase delegates to paymentMethodRepository`() = runTest {
        val expected = Resource.Success(emptyList<PaymentMethodDomainModel>())
        coEvery { paymentMethodRepository.fetchAllPaymentMethods() } returns expected

        val result = fetchPaymentMethodListUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { paymentMethodRepository.fetchAllPaymentMethods() }
    }

    @Test
    fun `GetPaymentMethodUseCase delegates to paymentMethodRepository`() = runTest {
        val mockData = mockk<PaymentMethodDomainModel>()
        val expected = Resource.Success(mockData)
        coEvery { paymentMethodRepository.getPaymentMethod("pm_123") } returns expected

        val result = getPaymentMethodUseCase("pm_123")

        assertEquals(expected, result)
        coVerify(exactly = 1) { paymentMethodRepository.getPaymentMethod("pm_123") }
    }

    @Test
    fun `UpdatePaymentMethodUseCase delegates to paymentMethodRepository`() = runTest {
        val expected: Resource<String?> = Resource.Success("Payment method updated")
        coEvery {
            paymentMethodRepository.updatePaymentMethod(
                paymentMethodId = "pm_123",
                name = "Credit Card",
                type = "CARD",
                cardDetails = null,
                bankAccountDetails = null,
                upiDetails = null,
                walletDetails = null
            )
        } returns expected

        val result = updatePaymentMethodUseCase(
            paymentMethodId = "pm_123",
            name = "Credit Card",
            type = "CARD"
        )

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            paymentMethodRepository.updatePaymentMethod(
                paymentMethodId = "pm_123",
                name = "Credit Card",
                type = "CARD",
                cardDetails = null,
                bankAccountDetails = null,
                upiDetails = null,
                walletDetails = null
            )
        }
    }
}
