package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class FetchCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {

    suspend operator fun invoke(): Resource<List<DropDownItemModel>> {
        return categoryRepository.fetchAllCategoryDropDown()
    }
}