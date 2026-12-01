package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.data.models.PaymentMethodResponseModel
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.presentation.budget.create.InputFieldState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentMethodRepositoryImplTest {

    private val apiEndPoint: ApiEndPoint = mockk()
    private lateinit var repository: PaymentMethodRepositoryImpl

    @Before
    fun setUp() {
        repository =
            PaymentMethodRepositoryImpl.getInstance(apiEndPoint) as PaymentMethodRepositoryImpl
    }

    @Test
    fun `deletePaymentMethod returns success when API is successful`() = runTest {
        val paymentMethodId = "pm_123"
        val expectedMessage = "Successfully deleted"
        coEvery { apiEndPoint.deletePaymentMethod(paymentMethodId) } returns ApiResponse(
            success = true,
            message = expectedMessage,
            data = null,
            error = null,
            meta = null
        )

        val result = repository.deletePaymentMethod(paymentMethodId)

        assertTrue(result is Resource.Success)
        assertEquals(expectedMessage, (result as Resource.Success).data)
    }

    @Test
    fun `deletePaymentMethod returns error when API fails`() = runTest {
        val paymentMethodId = "pm_123"
        val errorMessage = "Not found"
        coEvery { apiEndPoint.deletePaymentMethod(paymentMethodId) } returns ApiResponse(
            success = false,
            message = errorMessage,
            data = null,
            error = null,
            meta = null
        )

        val result = repository.deletePaymentMethod(paymentMethodId)

        assertTrue(result is Resource.Error)
        assertEquals(errorMessage, (result as Resource.Error).error.error)
    }

    @Test
    fun `getPaymentMethod returns success with mapped domain model`() = runTest {
        val paymentMethodId = "pm_123"
        val responseModel = PaymentMethodResponseModel(
            id = paymentMethodId,
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            details = mapOf("cardNumber" to "1234", "cardNickName" to "HDFC")
        )

        coEvery { apiEndPoint.getPaymentMethod(paymentMethodId) } returns ApiResponse(
            success = true,
            message = null,
            data = responseModel,
            error = null,
            meta = null
        )

        val result = repository.getPaymentMethod(paymentMethodId)

        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(paymentMethodId, data.id)
        assertEquals("My Card", data.name)
        assertEquals("CREDIT_CARD", data.type)
        assertEquals("1234", data.cardPaymentMethod?.cardNumber?.text)
        assertEquals("HDFC", data.cardPaymentMethod?.cardNickName?.text)
    }

    @Test
    fun `fetchAllPaymentMethods returns success with mapped list`() = runTest {
        val responseModel = PaymentMethodResponseModel(
            id = "pm_123",
            name = "My Card",
            type = "CREDIT_CARD",
            iconUrl = null,
            details = mapOf("cardNumber" to "1234", "cardNickName" to "HDFC")
        )

        coEvery { apiEndPoint.fetchAllPaymentMethods() } returns ApiResponse(
            success = true,
            message = null,
            data = listOf(responseModel),
            error = null,
            meta = null
        )

        val result = repository.fetchAllPaymentMethods()

        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(1, data.size)
        assertEquals("pm_123", data[0].id)
        assertEquals("My Card", data[0].name)
    }

    @Test
    fun `createPaymentMethod for CreditCard, BankAccount, Upi, Wallet returns success`() = runTest {
        coEvery { apiEndPoint.createPaymentMethod(any()) } returns ApiResponse(
            success = true,
            message = "Created",
            data = null,
            error = null,
            meta = null
        )

        val cardDetails =
            CardPaymentMethodDomainModel(InputFieldState("1234"), InputFieldState("CardNick"))
        val bankDetails = BankAccountPaymentMethodDomainModel(
            InputFieldState("9876"),
            InputFieldState("BankNick")
        )
        val upiDetails =
            UPIPaymentMethodDomainModel(InputFieldState("user@upi"), InputFieldState("GPay"))
        val walletDetails = WalletPaymentMethodDomainModel(InputFieldState("Paytm"))

        val cardResult = repository.createPaymentMethod(
            "Card",
            PaymentMethodType.CreditCard.type,
            cardDetails,
            null,
            null,
            null
        )
        val bankResult = repository.createPaymentMethod(
            "Bank",
            PaymentMethodType.BankAccount.type,
            null,
            bankDetails,
            null,
            null
        )
        val upiResult = repository.createPaymentMethod(
            "UPI",
            PaymentMethodType.Upi.type,
            null,
            null,
            upiDetails,
            null
        )
        val walletResult = repository.createPaymentMethod(
            "Wallet",
            PaymentMethodType.Wallet.type,
            null,
            null,
            null,
            walletDetails
        )

        assertTrue(cardResult is Resource.Success)
        assertTrue(bankResult is Resource.Success)
        assertTrue(upiResult is Resource.Success)
        assertTrue(walletResult is Resource.Success)
    }

    @Test
    fun `updatePaymentMethod returns success`() = runTest {
        coEvery { apiEndPoint.updatePaymentMethod(any(), any()) } returns ApiResponse(
            success = true,
            message = "Updated",
            data = null,
            error = null,
            meta = null
        )

        val result = repository.updatePaymentMethod(
            "pm1",
            "Name",
            PaymentMethodType.CreditCard.type,
            null,
            null,
            null,
            null
        )
        assertTrue(result is Resource.Success)
    }
}
