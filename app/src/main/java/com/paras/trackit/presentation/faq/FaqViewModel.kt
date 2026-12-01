package com.paras.trackit.presentation.faq

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FaqViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    @ApplicationContext private val context: Context
) : BaseViewModel<FaqState, FaqIntent, FaqEffect>() {

    companion object {
        private val staticFaqItems = listOf(
            FaqItemModel(
                id = 1,
                questionResId = R.string.faq_q_what_is_trackit,
                answerResId = R.string.faq_a_what_is_trackit,
                categoryResId = R.string.faq_category_general
            ),
            FaqItemModel(
                id = 2,
                questionResId = R.string.faq_q_is_trackit_free,
                answerResId = R.string.faq_a_is_trackit_free,
                categoryResId = R.string.faq_category_general
            ),
            FaqItemModel(
                id = 3,
                questionResId = R.string.faq_q_add_transaction,
                answerResId = R.string.faq_a_add_transaction,
                categoryResId = R.string.faq_category_transactions
            ),
            FaqItemModel(
                id = 4,
                questionResId = R.string.faq_q_edit_delete_transaction,
                answerResId = R.string.faq_a_edit_delete_transaction,
                categoryResId = R.string.faq_category_transactions
            ),
            FaqItemModel(
                id = 5,
                questionResId = R.string.faq_q_filter_transactions,
                answerResId = R.string.faq_a_filter_transactions,
                categoryResId = R.string.faq_category_transactions
            ),
            FaqItemModel(
                id = 6,
                questionResId = R.string.faq_q_create_budget,
                answerResId = R.string.faq_a_create_budget,
                categoryResId = R.string.faq_category_budgets
            ),
            FaqItemModel(
                id = 7,
                questionResId = R.string.faq_q_custom_categories,
                answerResId = R.string.faq_a_custom_categories,
                categoryResId = R.string.faq_category_budgets
            ),
            FaqItemModel(
                id = 8,
                questionResId = R.string.faq_q_data_security,
                answerResId = R.string.faq_a_data_security,
                categoryResId = R.string.faq_category_account
            ),
            FaqItemModel(
                id = 9,
                questionResId = R.string.faq_q_change_currency,
                answerResId = R.string.faq_a_change_currency,
                categoryResId = R.string.faq_category_account
            ),
            FaqItemModel(
                id = 10,
                questionResId = R.string.faq_q_dark_mode,
                answerResId = R.string.faq_a_dark_mode,
                categoryResId = R.string.faq_category_account
            )
        )

        private val staticCategories = listOf(
            FaqCategoryModel(categoryResId = R.string.faq_category_all, isSelected = true),
            FaqCategoryModel(categoryResId = R.string.faq_category_general, isSelected = false),
            FaqCategoryModel(
                categoryResId = R.string.faq_category_transactions,
                isSelected = false
            ),
            FaqCategoryModel(categoryResId = R.string.faq_category_budgets, isSelected = false),
            FaqCategoryModel(categoryResId = R.string.faq_category_account, isSelected = false)
        )
    }

    override fun initialState(): FaqState {
        return FaqState(
            categories = staticCategories,
            faqItems = staticFaqItems,
            filteredItems = staticFaqItems
        )
    }

    override suspend fun handleIntent(intent: FaqIntent) {
        when (intent) {
            is FaqIntent.LoadData -> {
                filterData(currentState().searchQuery, currentState().selectedCategoryResId)
            }

            is FaqIntent.OnBackButtonClicked -> {
                sendEffect(FaqEffect.NavigateBack)
            }

            is FaqIntent.OnSearchQueryChanged -> {
                setState { copy(searchQuery = intent.query) }
                filterData(intent.query, currentState().selectedCategoryResId)
            }

            is FaqIntent.OnCategorySelected -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.FAQ_SCREEN,
                    action = "category_filter_selected",
                    componentType = AnalyticsComponentType.CHIP,
                    componentName = intent.categoryResId.toString()
                )
                val selectedCatResId =
                    if (intent.categoryResId == R.string.faq_category_all) null else intent.categoryResId
                setState {
                    copy(
                        selectedCategoryResId = selectedCatResId,
                        categories = categories.map { cat ->
                            cat.copy(isSelected = (intent.categoryResId == cat.categoryResId) || ((selectedCatResId == null) && (cat.categoryResId == R.string.faq_category_all)))
                        }
                    )
                }
                filterData(currentState().searchQuery, selectedCatResId)
            }

            is FaqIntent.OnFaqItemToggled -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.FAQ_SCREEN,
                    action = "faq_item_toggled",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.id.toString()
                )
                val updatedItems = currentState().faqItems.map { item ->
                    if (item.id == intent.id) {
                        item.copy(isExpanded = item.isExpanded.not())
                    } else {
                        item
                    }
                }
                val updatedFiltered = currentState().filteredItems.map { item ->
                    if (item.id == intent.id) {
                        item.copy(isExpanded = item.isExpanded.not())
                    } else {
                        item
                    }
                }
                setState {
                    copy(
                        faqItems = updatedItems,
                        filteredItems = updatedFiltered
                    )
                }
            }
        }
    }

    private fun filterData(query: String, categoryResId: Int?) {
        viewModelScope.launch(Dispatchers.Default) {
            val filtered = currentState().faqItems.filter { item ->
                val matchesCategory = categoryResId == null || item.categoryResId == categoryResId
                val matchesQuery = if (query.isBlank()) {
                    true
                } else {
                    val questionStr = context.getString(item.questionResId)
                    val answerStr = context.getString(item.answerResId)
                    questionStr.contains(query, ignoreCase = true) || answerStr.contains(
                        query,
                        ignoreCase = true
                    )
                }
                matchesCategory && matchesQuery
            }
            setState { copy(filteredItems = filtered) }
        }
    }
}
