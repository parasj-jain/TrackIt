package com.paras.trackit.core.network.connectivity

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectivityModule {

    @Binds
    @Singleton
    abstract fun bindNetworkConnectivityObserver(
        impl: NetworkConnectivityObserverImpl
    ): NetworkConnectivityObserver
}
