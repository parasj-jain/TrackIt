package com.paras.trackit.domain.categories

import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class UpdateCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {

    suspend operator fun invoke(
        categoryId: String,
        name: String,
        description: String,
        type: TransactionType
    ): Resource<CategoryDomainModel> {
        return categoryRepository.updateCategory(
            categoryId, name, description, type
        )
    }

}