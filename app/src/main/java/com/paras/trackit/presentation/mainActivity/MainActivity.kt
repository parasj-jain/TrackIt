package com.paras.trackit.presentation.mainActivity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.rememberNavController
import com.paras.trackit.R
import com.paras.trackit.core.events.SessionExpiredEvent
import com.paras.trackit.core.managers.AppLockManager
import com.paras.trackit.core.managers.BiometricPromptManager
import com.paras.trackit.core.managers.ToastHost
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.ui.components.ProvideAppLocale
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.theme.ExpenseTrackerTheme
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.appearance.ThemeOption
import com.paras.trackit.presentation.navigation.ExpenseNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var appLockManager: AppLockManager

    @Inject
    lateinit var biometricPromptManager: BiometricPromptManager

    @Inject
    lateinit var userPreferencesManager: UserPreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                SessionExpiredEvent.events.collect {
                    userPreferencesManager.clearPreferences()
                    navigateToLogin()
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                appLockManager.isLocked.collect { locked ->
                    if (locked) {
                        showBiometricLockPrompt()
                    }
                }
            }
        }
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val userPreferences = viewModel.userPreferences.collectAsStateWithLifecycle()
            val isLocked = appLockManager.isLocked.collectAsStateWithLifecycle()

            ProvideAppLocale(languageCode = userPreferences.value.language) {
                ExpenseTrackerTheme(
                    when (userPreferences.value.theme) {
                        ThemeOption.DARK.name -> ThemeOption.DARK
                        ThemeOption.LIGHT.name -> ThemeOption.LIGHT
                        else -> ThemeOption.SYSTEM
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            val navHostController = rememberNavController()
                            ExpenseNavHost(
                                navHostController = navHostController,
                                innerPadding = PaddingValues(0.dp)
                            )
                            ToastHost(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(16.dp)
                            )

                            if (isLocked.value) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                        .clickable(enabled = true, onClick = {}),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_app_lock),
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = stringResource(R.string.app_is_locked),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.please_authenticate_to_continue),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground.copy(
                                                alpha = 0.7f
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(24.dp))
                                        ExpenseButton(
                                            buttonText = stringResource(R.string.unlock),
                                            buttonType = ExpenseButtonType.Default,
                                            onClick = {
                                                showBiometricLockPrompt()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showBiometricLockPrompt() {
        val title = getString(R.string.unlock_trackit)
        val subtitle = getString(R.string.device_lock_subtitle)
        if (biometricPromptManager.isDeviceLockAvailable()) {
            biometricPromptManager.showDeviceLockPrompt(
                activity = this,
                title = title,
                subtitle = subtitle,
                onSuccess = {
                    appLockManager.unlockApp()
                },
                onError = { _ -> }
            )
        } else {
            ToastManager.show(
                FormattedField(
                    formattedValue = getString(R.string.no_device_screen_lock),
                    value = null
                ),
                ToastType.Warning
            )
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
