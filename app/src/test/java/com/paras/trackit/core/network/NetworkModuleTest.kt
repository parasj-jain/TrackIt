package com.paras.trackit.core.network

import android.content.Context
import com.paras.trackit.core.util.APIConstants
import io.mockk.every
import io.mockk.mockk
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NetworkModuleTest {

    @Test
    fun `provideLoggingInterceptor returns interceptor with BODY level`() {
        val interceptor = NetworkModule.provideLoggingInterceptor()

        assertNotNull(interceptor)
        assertEquals(HttpLoggingInterceptor.Level.BODY, interceptor.level)
    }

    @Test
    fun `provideOkHttpClientBuilder returns builder from lazy OkHttpClient`() {
        val mockOkHttpClient = mockk<OkHttpClient>()
        val mockBuilder = mockk<OkHttpClient.Builder>()
        every { mockOkHttpClient.newBuilder() } returns mockBuilder

        val lazyClient = object : Lazy<OkHttpClient> {
            override val value: OkHttpClient = mockOkHttpClient
            override fun isInitialized(): Boolean = true
        }

        val result = NetworkModule.provideOkHttpClientBuilder(lazyClient)

        assertEquals(mockBuilder, result)
    }

    @Test
    fun `provideCache returns Cache with correct size and directory`() {
        val mockContext = mockk<Context>()
        val cacheDir = File("mock_cache_dir")
        every { mockContext.cacheDir } returns cacheDir

        val cache = NetworkModule.provideCache(mockContext)

        assertNotNull(cache)
        assertEquals(cacheDir, cache.directory)
        assertEquals(5L * 1024 * 1024, cache.maxSize())
    }

    @Test
    fun `provideAuthOkHttpClient returns configured OkHttpClient`() {
        val cache = mockk<Cache>()
        val loggingInterceptor = HttpLoggingInterceptor()
        val authInterceptor = mockk<AuthInterceptor>()

        val okHttpClient = NetworkModule.provideAuthOkHttpClient(
            cache,
            loggingInterceptor,
            authInterceptor
        )

        assertNotNull(okHttpClient)
        assertEquals(30000, okHttpClient.readTimeoutMillis)
        assertEquals(30000, okHttpClient.writeTimeoutMillis)
        assertEquals(30000, okHttpClient.connectTimeoutMillis)
        assertEquals(cache, okHttpClient.cache)

        val interceptors = okHttpClient.interceptors
        assertTrue(interceptors.contains(loggingInterceptor))
        assertTrue(interceptors.contains(authInterceptor))
    }

    @Test
    fun `provideAuthRetrofit returns Retrofit with correct base url and client`() {
        val mockOkHttpClient = OkHttpClient.Builder().build()

        val retrofit = NetworkModule.provideAuthRetrofit(mockOkHttpClient)

        assertNotNull(retrofit)
        assertEquals(APIConstants.BASE_URL, retrofit.baseUrl().toString())
    }
}
