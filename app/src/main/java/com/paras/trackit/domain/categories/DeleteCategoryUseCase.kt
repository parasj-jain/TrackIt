package com.paras.trackit.domain.categories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {

    suspend operator fun invoke(categoryId: String): Resource<Unit> {
        return categoryRepository.deleteCategory(categoryId)
    }

}