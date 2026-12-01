package com.paras.trackit.domain.tags

import com.paras.trackit.domain.repositories.TagRepository
import javax.inject.Inject

class DeleteTagUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {

    suspend operator fun invoke(tagId: String) = tagRepository.deleteTag(tagId)
}