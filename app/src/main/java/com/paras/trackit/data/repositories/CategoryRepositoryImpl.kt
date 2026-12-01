package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.CreateCategoryRequest
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.data.models.toCategoryDetailDomainModel
import com.paras.trackit.data.models.toCategoryDomainModel
import com.paras.trackit.data.models.toDropDownItemModel
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import kotlinx.coroutines.Dispatchers

class CategoryRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager
) : CategoryRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint,
            formatterManager: FormatterManager
        ) : CategoryRepository {
            return CategoryRepositoryImpl(apiEndPoint, formatterManager)
        }
    }

    override suspend fun fetchAllCategories(): Resource<List<CategoryDomainModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchAllCategories()
            if (response.success) {
                response.data?.map { it.toCategoryDomainModel(formatterManager) } ?: emptyList()
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun fetchAllCategoryDropDown(): Resource<List<DropDownItemModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchAllCategories()
            if (response.success) {
                response.data?.map { it.toDropDownItemModel() } ?: emptyList()
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun fetchAllCategoriesWithTransaction(): Resource<List<CategoryDomainModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchAllCategoriesWithTransaction()
            if (response.success) {
                response.data?.map { it.toCategoryDomainModel(formatterManager) } ?: emptyList()
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun createCategory(
        name: String,
        description: String,
        type: TransactionType
    ): Resource<CategoryDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.createCategory(
                CreateCategoryRequest(
                    name = name,
                    description = description,
                    type = type.type
                )
            )
            if (response.success) {
                response.data?.toCategoryDomainModel(formatterManager)
                    ?: throw Exception("Failed to create category")
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun getCategoryPageById(categoryId: String): Resource<CategoryDetailDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchCategoryPageById(categoryId = categoryId)
            if (response.success) {
                response.data?.toCategoryDetailDomainModel(formatterManager)
                    ?: throw Exception("Failed to fetch category details")
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun getCategoryById(categoryId: String): Resource<CategoryDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchCategoryById(categoryId = categoryId)
            if (response.success) {
                response.data?.toCategoryDomainModel(formatterManager)
                    ?: throw Exception("Failed to fetch category details")
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun updateCategory(
        categoryId: String,
        name: String,
        description: String,
        type: TransactionType
    ): Resource<CategoryDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.updateCategoryById(
                categoryId = categoryId,
                createCategoryRequest = CreateCategoryRequest(
                    name = name,
                    description = description,
                    type = type.type
                )
            )
            if (response.success) {
                response.data?.toCategoryDomainModel(formatterManager)
                    ?: throw Exception("Failed to Update category details")
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun deleteCategory(categoryId: String): Resource<Unit> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.deleteCategoryById(categoryId)
            if (!response.success) {
                throw Exception(response.error?.message)
            }
        })
    }

}