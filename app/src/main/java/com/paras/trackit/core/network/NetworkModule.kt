package com.paras.trackit.core.network

import android.content.Context
import com.paras.trackit.BuildConfig
import com.paras.trackit.core.util.APIConstants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE
        }
    }

    // Use newBuilder() to customize so that thread-pool and connection-pool same are used
    @Provides
    fun provideOkHttpClientBuilder(
        okHttpClient: Lazy<OkHttpClient>
    ): OkHttpClient.Builder {
        return okHttpClient.value.newBuilder()
    }

    @Provides
    @Singleton
    fun provideCache(
        @ApplicationContext context: Context
    ) : Cache {
        val cacheSize = (5 * 1024 * 1024).toLong()
        return Cache(context.cacheDir, cacheSize)
    }

    @Provides
    @Singleton
    fun provideAuthOkHttpClient(
        cache: Cache,
        loggingInterceptors: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
        builder.cache(cache)
        builder.readTimeout(30000, TimeUnit.MILLISECONDS)
        builder.writeTimeout(30000, TimeUnit.MILLISECONDS)
        builder.connectTimeout(30000, TimeUnit.MILLISECONDS)
        builder.interceptors().apply {
            add(loggingInterceptors)
            add(authInterceptor)
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideAuthRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .client(okHttpClient)
            .baseUrl(APIConstants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .callFactory { request -> okHttpClient.newCall(request) }
            .build()
    }
}