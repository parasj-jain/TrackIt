package com.paras.trackit.domain.categories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class FetchCategoryDetailPageUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {

    suspend operator fun invoke(categoryId: String): Resource<CategoryDetailDomainModel> {
        return categoryRepository.getCategoryPageById(categoryId)
    }

}