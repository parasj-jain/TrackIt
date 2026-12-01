package com.paras.trackit.domain.repositories

import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.models.CategoryDomainModel

interface CategoryRepository {

    suspend fun fetchAllCategories() : Resource<List<CategoryDomainModel>>

    suspend fun fetchAllCategoryDropDown(): Resource<List<DropDownItemModel>>

    suspend fun fetchAllCategoriesWithTransaction() : Resource<List<CategoryDomainModel>>

    suspend fun createCategory(
        name: String,
        description: String,
        type: TransactionType
    ) : Resource<CategoryDomainModel>

    suspend fun getCategoryPageById(categoryId: String): Resource<CategoryDetailDomainModel>

    suspend fun getCategoryById(categoryId: String): Resource<CategoryDomainModel>

    suspend fun updateCategory(
        categoryId: String,
        name: String,
        description: String,
        type: TransactionType
    ): Resource<CategoryDomainModel>

    suspend fun deleteCategory(
        categoryId: String
    ): Resource<Unit>

}