package com.paras.trackit.core.managers

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class GoogleSignInManager @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val getGoogleIdOption: GetGoogleIdOption
) {

    suspend fun signIn(context: Context): Result<FirebaseUser?> {
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(getGoogleIdOption.serverClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .apply {
                    getGoogleIdOption.nonce?.let { setNonce(it) }
                }
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                firebaseSignInWithGoogle(idToken)
            } else {
                Timber.e("Unexpected credential type: ${credential.type}")
                Result.failure(Exception("Unexpected credential type: ${credential.type}"))
            }
        } catch (e: GetCredentialCancellationException) {
            Timber.d("Google Sign-In canceled by user.")
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Timber.e(e, "No credentials available for Google Sign-In.")
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Google Sign-In failed: ${e.message}")
            Result.failure(e)
        }
    }

    private suspend fun firebaseSignInWithGoogle(idToken: String): Result<FirebaseUser?> {
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        return suspendCancellableCoroutine { continuation ->
            firebaseAuth.signInWithCredential(firebaseCredential)
                .addOnCompleteListener(Dispatchers.IO.asExecutor()) { task ->
                    if (task.isSuccessful) {
                        continuation.resume(Result.success(task.result?.user))
                    } else {
                        continuation.resume(
                            Result.failure(
                                task.exception ?: Exception("Firebase auth failed")
                            )
                        )
                    }
                }
        }
    }
}
