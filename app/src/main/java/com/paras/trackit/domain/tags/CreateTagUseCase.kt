package com.paras.trackit.domain.tags

import com.paras.trackit.domain.repositories.TagRepository
import javax.inject.Inject

class CreateTagUseCase @Inject constructor(
    private val tagRepository: TagRepository
) {

    suspend operator fun invoke(name: String) = tagRepository.createTag(name)
}