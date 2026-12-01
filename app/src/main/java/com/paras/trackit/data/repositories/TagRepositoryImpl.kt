package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.CreateTagRequest
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.data.models.toTagDomainModel
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.domain.repositories.TagRepository
import kotlinx.coroutines.Dispatchers

class TagRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint
) : TagRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint
        ): TagRepositoryImpl {
            return TagRepositoryImpl(
                apiEndPoint = apiEndPoint
            )
        }
    }

    override suspend fun createTag(name: String): Resource<TagDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.createTag(CreateTagRequest(name = name))
            response.data?.takeIf { response.success }?.toTagDomainModel() ?: run {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun updateTag(
        tagId: String,
        name: String
    ): Resource<TagDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.updateTag(tagId, CreateTagRequest(name = name))
            response.data?.takeIf { response.success }?.toTagDomainModel() ?: run {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun fetchTags(): Resource<List<TagDomainModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchTags()
            if (response.success) {
                response.data?.map { it.toTagDomainModel() } ?: emptyList()
            } else {
                throw Exception(response.error?.message)
            }
        })
    }

    override suspend fun deleteTag(tagId: String): Resource<Boolean> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.deleteTag(tagId)
            if (response.success) {
                true
            } else {
                throw Exception(response.error?.message)
            }
        })
    }
}