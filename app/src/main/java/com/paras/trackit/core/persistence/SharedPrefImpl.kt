@file:Suppress("DEPRECATION")

package com.paras.trackit.core.persistence

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import timber.log.Timber
import java.security.KeyStore

class SharedPrefImpl private constructor(
    context: Context,
    prefFileName: String
) : SharedPref {

    companion object {
        private const val SECURE_SUFFIX = "_secure"

        @Volatile
        private var instance: SharedPrefImpl? = null

        fun getInstance(
            context: Context,
            prefFileName: String
        ) : SharedPref {
            return instance ?: synchronized(this) {
                instance ?: SharedPrefImpl(
                    context.applicationContext,
                    prefFileName
                ).also { instance = it }
            }
        }
    }

    private var sharedPreference: SharedPreferences =
        createEncryptedSharedPreferences(context, prefFileName)

    private fun createEncryptedSharedPreferences(
        context: Context,
        fileName: String
    ): SharedPreferences {
        val secureFileName = "${fileName}${SECURE_SUFFIX}"
        return try {
            getEncryptedSharedPreferencesInstance(context, secureFileName).also { encryptedPrefs ->
                migrateOldSharedPreferences(context, fileName, encryptedPrefs)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error initializing EncryptedSharedPreferences, attempting recovery")
            try {
                // Delete corrupted encrypted shared preferences file and clear KeyStore master key
                context.deleteSharedPreferences(secureFileName)
                deleteMasterKey()

                getEncryptedSharedPreferencesInstance(context, secureFileName)
            } catch (fallbackEx: Exception) {
                Timber.e(
                    fallbackEx,
                    "Recovery creation failed for EncryptedSharedPreferences"
                )
                throw RuntimeException(
                    "Failed to initialize EncryptedSharedPreferences securely",
                    fallbackEx
                )
            }
        }
    }

    private fun getEncryptedSharedPreferencesInstance(
        context: Context,
        secureFileName: String
    ): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            secureFileName,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun deleteMasterKey() {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            keyStore.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
        } catch (e: Exception) {
            Timber.e(e, "Error deleting MasterKey from KeyStore during recovery")
        }
    }

    private fun migrateOldSharedPreferences(
        context: Context,
        oldFileName: String,
        encryptedPrefs: SharedPreferences
    ) {
        try {
            val oldPrefs = context.getSharedPreferences(oldFileName, Context.MODE_PRIVATE)
            val oldEntries = oldPrefs.all
            if (oldEntries.isNotEmpty()) {
                encryptedPrefs.edit {
                    for ((key, value) in oldEntries) {
                        when (value) {
                            is String -> putString(key, value)
                            is Boolean -> putBoolean(key, value)
                            is Int -> putInt(key, value)
                            is Long -> putLong(key, value)
                            is Float -> putFloat(key, value)
                            is Set<*> -> {
                                @Suppress("UNCHECKED_CAST")
                                putStringSet(key, value as Set<String>)
                            }
                        }
                    }
                }
                oldPrefs.edit { clear() }
                Timber.d("Migrated %d keys to EncryptedSharedPreferences", oldEntries.size)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error migrating old SharedPreferences data")
        }
    }

    override fun getString(key: String, defVal: String?): String? {
        return sharedPreference.getString(key, defVal)
    }

    override fun getInt(key: String, defVal: Int?): Int {
        return sharedPreference.getInt(key, defVal ?: 0)
    }

    override fun getBoolean(key: String, defVal: Boolean?): Boolean {
        return sharedPreference.getBoolean(key, defVal ?: false)
    }

    override fun getLong(key: String, defVal: Long?): Long {
        return sharedPreference.getLong(key, defVal ?: 0L)
    }

    override fun putString(key: String, value: String) {
        sharedPreference.edit { putString(key, value) }
    }

    override fun putInt(key: String, value: Int) {
        sharedPreference.edit { putInt(key, value) }
    }

    override fun putBoolean(key: String, value: Boolean) {
        sharedPreference.edit { putBoolean(key, value) }
    }

    override fun putLong(key: String, value: Long) {
        sharedPreference.edit { putLong(key, value) }
    }

    override fun removeKey(key: String) {
        sharedPreference.edit { remove(key) }
    }
}
