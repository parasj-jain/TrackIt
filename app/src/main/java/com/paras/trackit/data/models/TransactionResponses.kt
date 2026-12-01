package com.paras.trackit.data.models

import com.paras.trackit.R
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.AmountFilterModel
import com.paras.trackit.domain.models.DateFilterModel
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel

// Transaction List

data class EntityFilterListModel(
    val id: String,
    val name: String,
    val icon: String? = null,
    val type: String? = null,
    val isSelected: Boolean
)

fun EntityFilterListModel.toDropDownItemModel(
    iconPlaceholderResId: Int
): DropDownItemModel {
    return DropDownItemModel(
        id = this.id,
        title = this.name,
        type = this.type,
        icon = this.icon,
        iconPlaceholderResId = iconPlaceholderResId,
        isSelected = this.isSelected,
    )
}

data class FilterResponseModel(
    val limit: Int,
    val categories: List<EntityFilterListModel>,
    val paymentMethods: List<EntityFilterListModel>,
    val tags: List<EntityFilterListModel>,
    val type: String?,
    val from: Long?,
    val to: Long?,
    val minAmount: Double?,
    val maxAmount: Double?
)

fun FilterResponseModel.toFilterDomainModel(): FilterDomainModel {
    return FilterDomainModel(
        dateFilter = DateFilterModel(
            from = this.from,
            to = this.to
        ),
        amountFilter = AmountFilterModel(
            minAmount = this.minAmount,
            maxAmount = this.maxAmount
        ),
        typeFilter = this.type,
        categoryFilter = this.categories.map { it.toDropDownItemModel(R.drawable.ic_category) },
        paymentMethodFilter = this.paymentMethods.map { it.toDropDownItemModel(R.drawable.ic_card) },
        tags = this.tags.map { it.toDropDownItemModel(R.drawable.ic_tag) },
    )
}

data class Meta(
    val nextCursor: String? = null,
    val hasMore: Boolean,
    val filters: FilterResponseModel
)

data class CreateTransactionResponse(
    val id: String,
    val amount: String,
    val type: String
)

data class TransactionResponseModel(
    val id: String,
    val amount: Double,
    val category: CategoryResponseModel,
    val type: String,
    val icon: String?,
    val header: Long?,
    val occurredAt: Long,
    val dateLabel: Long,
//    val time: String,
    val merchant: String,
    val notes: String?,
    val attachments: List<String>?,
    val tags: List<TagResponseModel>,
    val currency: String?,
    val paymentMethod: PaymentMethodResponseModel
)

data class TransactionAddResponseModel(
    val categories: List<CategoryResponseModel>,
    val paymentMethods: List<PaymentMethodResponseModel>,
    val tags: List<TagResponseModel>
)

fun TransactionResponseModel.toTransactionDomainModel(
    formatterManager: FormatterManager
): TransactionDomainModel {
    try {
        return TransactionDomainModel(
            id = this.id,
            amount = FormattedField(
                formattedValue = formatterManager.formatAmount(this.amount),
                value = this.amount
            ),
            category = this.category.toCategoryDomainModel(formatterManager),
            type = this.type,
            date = FormattedField(
                formattedValue = formatterManager.formatDateWithTime(this.occurredAt),
                value = this.occurredAt
            ),
            header = this.header?.let {
                FormattedField(
                    formattedValue = formatterManager.formatDate(it),
                    value = it
                )
            },
            time = formatterManager.formatTime(this.occurredAt),
            icon = this.icon,
            notes = this.notes,
            attachments = this.attachments,
            tags = this.tags.map { it.toDropDownItemModel() },
            currency = this.currency,
            merchant = this.merchant,
            paymentMethod = this.paymentMethod.toPaymentMethodDomainModel(),
            toastMessage = ""
        )
    } catch (e: Exception) {
        throw Exception("Error converting TransactionResponseModel to TransactionDomainModel: ${e.message}")
    }
}
