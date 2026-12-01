package com.paras.trackit.core.di

import android.content.Context
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.BuildConfig
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.persistence.SharedPrefImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object CommonModules {

    @Provides
    @Singleton
    fun provideSharedPref(
        @ApplicationContext context: Context
    ) : SharedPref {
        return SharedPrefImpl.getInstance(context, BuildConfig.SHARED_PREF_NAME)
    }

    @Provides
    @Singleton
    fun provideFormatterManager(
        sharedPref: SharedPref
    ) : FormatterManager {
        return FormatterManager.getInstance(sharedPref)
    }

    @Provides
    @Singleton
    fun provideUserPreferencesManager(
        sharedPref: SharedPref
    ): com.paras.trackit.core.managers.UserPreferencesManager {
        return com.paras.trackit.core.managers.UserPreferencesManager(sharedPref)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideGetGoogleIdOption(): GetGoogleIdOption {
        return GetGoogleIdOption.Builder()
            // Your server's client ID, not your Android client ID.
            .setServerClientId(BuildConfig.GOOGLE_SIGN_IN_CLIENT_ID)
            // Allow selecting any Google account on first sign-in
            .setFilterByAuthorizedAccounts(false)
            .build()
    }

}