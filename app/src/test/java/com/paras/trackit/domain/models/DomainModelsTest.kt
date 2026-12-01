package com.paras.trackit.domain.models

import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.data.models.CategoryResponseModel
import com.paras.trackit.data.models.PaymentMethodResponseModel
import com.paras.trackit.data.models.TagResponseModel
import com.paras.trackit.data.models.TransactionAddResponseModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DomainModelsTest {

    @Test
    fun `TagDomainModel toDropDownItem converts properly`() {
        val tag = TagDomainModel(id = "tag1", name = "Groceries", transactionCount = 5)
        val dropDown = tag.toDropDownItem()

        assertEquals("tag1", dropDown.id)
        assertEquals("Groceries", dropDown.title)
        assertFalse(dropDown.isSelected)
    }

    @Test
    fun `PaymentMethodDomainModel toDropDownItemModel converts properly for all types`() {
        val cardModel = PaymentMethodDomainModel(
            id = "pm1",
            name = "Credit Card",
            type = PaymentMethodType.CreditCard.type,
            iconUrl = "icon"
        )
        val dropDown = cardModel.toDropDownItemModel()
        assertEquals("pm1", dropDown.id)
        assertEquals("Credit Card", dropDown.header)

        val cashModel = PaymentMethodDomainModel(
            id = "pm2",
            name = "Cash",
            type = PaymentMethodType.Cash.type,
            iconUrl = null
        )
        val cashDropDown = cashModel.toDropDownItemModel()
        assertEquals("Cash", cashDropDown.title)
    }

    @Test
    fun `TransactionAddResponseModel toTransactionAddPageDomainModel converts DTO to domain model`() {
        val response = TransactionAddResponseModel(
            categories = listOf(CategoryResponseModel("c1", "Food", "Desc", "EXPENSE", null)),
            paymentMethods = listOf(
                PaymentMethodResponseModel(
                    "p1",
                    "Card",
                    "CREDIT_CARD",
                    null,
                    emptyMap()
                )
            ),
            tags = listOf(TagResponseModel("t1", "Tag", 2))
        )

        val domain = response.toTransactionAddPageDomainModel()

        assertEquals(1, domain.categories.size)
        assertEquals("c1", domain.categories[0].id)
        assertEquals(1, domain.paymentMethods.size)
        assertEquals("p1", domain.paymentMethods[0].id)
        assertEquals(1, domain.tags.size)
        assertEquals("t1", domain.tags[0].id)
    }
}
