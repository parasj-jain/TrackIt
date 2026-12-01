package com.paras.trackit.core.di

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.data.repositories.BudgetRepositoryImpl
import com.paras.trackit.data.repositories.CategoryRepositoryImpl
import com.paras.trackit.data.repositories.InsightRepositoryImpl
import com.paras.trackit.data.repositories.PageRepositoryImpl
import com.paras.trackit.data.repositories.PaymentMethodRepositoryImpl
import com.paras.trackit.data.repositories.TagRepositoryImpl
import com.paras.trackit.data.repositories.TransactionRepositoryImpl
import com.paras.trackit.data.repositories.UserRepositoryImpl
import com.paras.trackit.domain.repositories.BudgetRepository
import com.paras.trackit.domain.repositories.CategoryRepository
import com.paras.trackit.domain.repositories.InsightRepository
import com.paras.trackit.domain.repositories.PageRepository
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import com.paras.trackit.domain.repositories.TagRepository
import com.paras.trackit.domain.repositories.TransactionRepository
import com.paras.trackit.domain.repositories.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTransactionRepository(
        apiEndPoint: ApiEndPoint,
        formatterManager: FormatterManager
    ) : TransactionRepository {
        return TransactionRepositoryImpl.getInstance(
            apiEndPoint = apiEndPoint,
            formatterManager = formatterManager
        )
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        apiEndPoint: ApiEndPoint,
        formatterManager: FormatterManager
    ) : CategoryRepository {
        return CategoryRepositoryImpl.getInstance(apiEndPoint, formatterManager)
    }

    @Provides
    @Singleton
    fun providePaymentMethodRepository(
        apiEndPoint: ApiEndPoint
    ) : PaymentMethodRepository {
        return PaymentMethodRepositoryImpl.getInstance(
            apiEndPoint = apiEndPoint
        )
    }

    @Provides
    @Singleton
    fun providePageRepository(
        apiEndPoint: ApiEndPoint,
        formatterManager: FormatterManager
    ) : PageRepository {
        return PageRepositoryImpl.getInstance(apiEndPoint, formatterManager)
    }

    @Provides
    @Singleton
    fun provideInsightRepository(
        apiEndPoint: ApiEndPoint,
        formatterManager: FormatterManager
    ): InsightRepository {
        return InsightRepositoryImpl.getInstance(
            apiEndPoint = apiEndPoint,
            formatterManager = formatterManager
        )
    }

    @Provides
    @Singleton
    fun provideTagRepository(
        apiEndPoint: ApiEndPoint
    ): TagRepository {
        return TagRepositoryImpl.getInstance(
            apiEndPoint = apiEndPoint
        )
    }

    @Provides
    @Singleton
    fun provideBudgetRepository(
        apiEndPoint: ApiEndPoint,
        formatterManager: FormatterManager
    ): BudgetRepository {
        return BudgetRepositoryImpl.getInstance(apiEndPoint, formatterManager)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        apiEndPoint: ApiEndPoint
    ): UserRepository {
        return UserRepositoryImpl.getInstance(apiEndPoint)
    }

}