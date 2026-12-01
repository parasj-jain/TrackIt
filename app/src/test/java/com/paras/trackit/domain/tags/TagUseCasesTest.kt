package com.paras.trackit.domain.tags

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.domain.repositories.TagRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TagUseCasesTest {

    private val tagRepository: TagRepository = mockk()

    private lateinit var createTagUseCase: CreateTagUseCase
    private lateinit var deleteTagUseCase: DeleteTagUseCase
    private lateinit var fetchTagsUseCase: FetchTagsUseCase

    @Before
    fun setUp() {
        createTagUseCase = CreateTagUseCase(tagRepository)
        deleteTagUseCase = DeleteTagUseCase(tagRepository)
        fetchTagsUseCase = FetchTagsUseCase(tagRepository)
    }

    @Test
    fun `CreateTagUseCase delegates to tagRepository`() = runTest {
        val tagModel = TagDomainModel(id = "tag_1", name = "Urgent", transactionCount = 0)
        val expected = Resource.Success(tagModel)
        coEvery { tagRepository.createTag("Urgent") } returns expected

        val result = createTagUseCase("Urgent")

        assertEquals(expected, result)
        coVerify(exactly = 1) { tagRepository.createTag("Urgent") }
    }

    @Test
    fun `DeleteTagUseCase delegates to tagRepository`() = runTest {
        val expected = Resource.Success(true)
        coEvery { tagRepository.deleteTag("tag_1") } returns expected

        val result = deleteTagUseCase("tag_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { tagRepository.deleteTag("tag_1") }
    }

    @Test
    fun `FetchTagsUseCase delegates to tagRepository`() = runTest {
        val expected = Resource.Success(emptyList<TagDomainModel>())
        coEvery { tagRepository.fetchTags() } returns expected

        val result = fetchTagsUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { tagRepository.fetchTags() }
    }
}
