package com.paras.trackit.presentation.faq

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState

data class FaqItemModel(
    val id: Int,
    val questionResId: Int,
    val answerResId: Int,
    val categoryResId: Int,
    val isExpanded: Boolean = false
)

data class FaqCategoryModel(
    val categoryResId: Int,
    val isSelected: Boolean = false
)

data class FaqState(
    val searchQuery: String = "",
    val selectedCategoryResId: Int? = null,
    val categories: List<FaqCategoryModel> = emptyList(),
    val faqItems: List<FaqItemModel> = emptyList(),
    val filteredItems: List<FaqItemModel> = emptyList()
) : UiState

sealed interface FaqIntent : UiIntent {
    object LoadData : FaqIntent
    object OnBackButtonClicked : FaqIntent
    data class OnSearchQueryChanged(val query: String) : FaqIntent
    data class OnCategorySelected(val categoryResId: Int?) : FaqIntent
    data class OnFaqItemToggled(val id: Int) : FaqIntent
}

sealed interface FaqEffect : UiEffect {
    object NavigateBack : FaqEffect
}
