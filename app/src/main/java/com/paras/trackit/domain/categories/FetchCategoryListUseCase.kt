package com.paras.trackit.domain.categories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import javax.inject.Inject

class FetchCategoryListUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke() : Resource<List<CategoryDomainModel>> {
        return categoryRepository.fetchAllCategoriesWithTransaction()
    }
}