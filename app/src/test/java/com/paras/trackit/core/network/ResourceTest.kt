package com.paras.trackit.core.network

import com.paras.trackit.core.network.models.ErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ResourceTest {

    @Test
    fun `Resource Success holds data`() {
        val success = Resource.Success("TestData")
        assertEquals("TestData", success.data)
    }

    @Test
    fun `Resource Error holds error response`() {
        val errorResponse = ErrorResponse(code = 400, message = "Bad Request")
        val error = Resource.Error<String>(errorResponse)
        assertEquals(errorResponse, error.error)
    }

    @Test
    fun `Resource Loading creates instance`() {
        val loading = Resource.Loading<String>()
        assertNotNull(loading)
    }
}
