package com.paras.trackit.core.network.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RequestModelsTest {

    @Test
    fun `CreateTransactionRequest default parameters and copy`() {
        val request = CreateTransactionRequest(
            amount = "100.0",
            categoryId = "cat1",
            type = "Expense",
            occurredAt = 10000L,
            paymentMethodId = "pm1"
        )

        assertEquals("100.0", request.amount)
        assertEquals("cat1", request.categoryId)
        assertEquals("Expense", request.type)
        assertEquals(10000L, request.occurredAt)
        assertEquals("pm1", request.paymentMethodId)
        assertNull(request.notes)
        assertNull(request.merchant)
        assertEquals(emptyList<String>(), request.tagIds)

        val copyRequest =
            request.copy(notes = "Dinner", merchant = "Restaurant", tagIds = listOf("t1"))
        assertEquals("Dinner", copyRequest.notes)
        assertEquals("Restaurant", copyRequest.merchant)
        assertEquals(listOf("t1"), copyRequest.tagIds)
    }

    @Test
    fun `CreateCategoryRequest parameters`() {
        val request = CreateCategoryRequest(
            name = "Food",
            description = "Groceries and Dining",
            type = "Expense"
        )
        assertEquals("Food", request.name)
        assertEquals("Groceries and Dining", request.description)
        assertEquals("Expense", request.type)
    }

    @Test
    fun `CreateTagRequest parameters`() {
        val request = CreateTagRequest(name = "Urgent")
        assertEquals("Urgent", request.name)
    }

    @Test
    fun `CreateBudgetRequestModel parameters`() {
        val request = CreateBudgetRequestModel(
            name = "Monthly Budget",
            amount = "5000",
            categoryId = "cat1",
            startDate = 1000L,
            endDate = 2000L
        )
        assertEquals("Monthly Budget", request.name)
        assertEquals("5000", request.amount)
        assertEquals("cat1", request.categoryId)
        assertEquals(1000L, request.startDate)
        assertEquals(2000L, request.endDate)
    }
}
