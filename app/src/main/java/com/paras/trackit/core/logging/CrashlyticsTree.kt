package com.paras.trackit.core.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * A [Timber.Tree] that routes production logs and non-fatal errors to Firebase Crashlytics.
 */
class CrashlyticsTree(
    private val crashlytics: FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
) : Timber.Tree() {

    public override fun isLoggable(tag: String?, priority: Int): Boolean {
        // Log INFO, WARN, ERROR, and ASSERT in production builds. Ignore VERBOSE and DEBUG.
        return priority >= Log.INFO
    }

    public override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (!isLoggable(tag, priority)) {
            return
        }

        val formattedMessage = if (!tag.isNullOrBlank()) "[$tag] $message" else message

        // Pass message to Crashlytics log buffer as breadcrumbs
        crashlytics.log(formattedMessage)

        // Record non-fatal exception if a throwable is present or if priority is ERROR/ASSERT
        if (t != null) {
            crashlytics.recordException(t)
        } else if (priority >= Log.ERROR) {
            crashlytics.recordException(Exception(formattedMessage))
        }
    }
}
