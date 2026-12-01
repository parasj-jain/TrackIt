package com.paras.trackit.domain.tags

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.domain.repositories.TagRepository
import javax.inject.Inject

class UpdateTagUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {

    suspend operator fun invoke(
        tagId: String,
        name: String
    ): Resource<TagDomainModel> {
        return tagRepository.updateTag(tagId, name)
    }
}