package com.paras.trackit.domain.repositories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.TagDomainModel

interface TagRepository {

    suspend fun createTag(
        name: String
    ): Resource<TagDomainModel>

    suspend fun updateTag(
        tagId: String,
        name: String
    ): Resource<TagDomainModel>

    suspend fun fetchTags(): Resource<List<TagDomainModel>>

    suspend fun deleteTag(tagId: String): Resource<Boolean>
}