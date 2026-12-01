package com.paras.trackit.core.ui.components

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun ProvideAppLocale(
    languageCode: String,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val currentConfiguration = LocalConfiguration.current
    val locale = remember(languageCode) { Locale.forLanguageTag(languageCode) }

    val configuration = remember(languageCode, currentConfiguration) {
        Configuration(currentConfiguration).apply {
            setLocale(locale)
        }
    }

    val updatedContext = remember(languageCode, context, configuration) {
        val configContext = context.createConfigurationContext(configuration)
        object : ContextWrapper(configContext) {
            override fun getBaseContext(): Context {
                return context
            }
        }
    }

    CompositionLocalProvider(
        LocalContext provides updatedContext,
        LocalConfiguration provides configuration,
        content = content,
    )
}
