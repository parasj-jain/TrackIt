package com.paras.trackit.domain.categories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class FetchCategoryDetailUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {

    suspend operator fun invoke(categoryId: String): Resource<CategoryDomainModel> {
        return categoryRepository.getCategoryById(categoryId)
    }

}