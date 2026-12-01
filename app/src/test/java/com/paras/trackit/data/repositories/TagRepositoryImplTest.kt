package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.CreateTagRequest
import com.paras.trackit.data.models.TagResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TagRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var tagRepository: TagRepositoryImpl

    @Before
    fun setUp() {
        apiEndPoint = mockk()
        tagRepository = TagRepositoryImpl.getInstance(apiEndPoint)
    }

    @Test
    fun `createTag should return Success with domain model on success`() = runTest {
        // Arrange
        val name = "NewTag"
        val request = CreateTagRequest(name = name)
        val responseModel = TagResponseModel(id = "tag_1", name = name, transactionCount = 0)
        val apiResponse = ApiResponse<TagResponseModel, Any>(
            success = true,
            message = "Success",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.createTag(request) } returns apiResponse

        // Act
        val result = tagRepository.createTag(name)

        // Assert
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals("tag_1", data.id)
        assertEquals("NewTag", data.name)
    }

    @Test
    fun `updateTag should return Success with domain model on success`() = runTest {
        // Arrange
        val tagId = "tag_1"
        val name = "UpdatedTag"
        val request = CreateTagRequest(name = name)
        val responseModel = TagResponseModel(id = tagId, name = name, transactionCount = 5)
        val apiResponse = ApiResponse<TagResponseModel, Any>(
            success = true,
            message = "Success",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.updateTag(tagId, request) } returns apiResponse

        // Act
        val result = tagRepository.updateTag(tagId, name)

        // Assert
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals("tag_1", data.id)
        assertEquals("UpdatedTag", data.name)
    }

    @Test
    fun `fetchTags should return Success with list of domain models on success`() = runTest {
        // Arrange
        val responseModel = TagResponseModel(id = "tag_1", name = "Tag 1", transactionCount = 2)
        val apiResponse = ApiResponse<List<TagResponseModel>, Any>(
            success = true,
            message = "Success",
            data = listOf(responseModel),
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchTags() } returns apiResponse

        // Act
        val result = tagRepository.fetchTags()

        // Assert
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(1, data.size)
        assertEquals("tag_1", data[0].id)
    }

    @Test
    fun `deleteTag should return Success with true on success`() = runTest {
        // Arrange
        val tagId = "tag_1"
        val apiResponse = ApiResponse<Any, Any>(
            success = true,
            message = "Success",
            data = null,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.deleteTag(tagId) } returns apiResponse

        // Act
        val result = tagRepository.deleteTag(tagId)

        // Assert
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(true, data)
    }
}
