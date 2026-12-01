package com.paras.trackit.core.managers

import android.content.Context
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.auth.FirebaseAuth
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GoogleSignInManagerTest {

    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val getGoogleIdOption: GetGoogleIdOption = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)

    private lateinit var manager: GoogleSignInManager

    @Before
    fun setUp() {
        every { getGoogleIdOption.serverClientId } returns "server_client_id"
        every { getGoogleIdOption.nonce } returns "nonce"

        manager = GoogleSignInManager(firebaseAuth, getGoogleIdOption)
    }

    @Test
    fun `signIn handles exception when credential manager fails on JVM`() = runTest {
        val result = manager.signIn(context)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() != null)
    }
}
