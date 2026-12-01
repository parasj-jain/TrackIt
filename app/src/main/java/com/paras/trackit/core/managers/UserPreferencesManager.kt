package com.paras.trackit.core.managers

import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.DefaultValues
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.presentation.appearance.ThemeOption
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class UserPreferences(
    val name: String = EMPTY,
    val email: String = EMPTY,
    val emailVerified: Boolean = false,
    val currency: String = DefaultValues.DEFAULT_CURRENCY,
    val timezone: String = DefaultValues.DEFAULT_TIMEZONE,
    val language: String = DefaultValues.DEFAULT_LANGUAGE,
    val dateFormat: String = DefaultValues.DEFAULT_DATE_FORMAT,
    val transactionType: String = DefaultValues.DEFAULT_TRANSACTION_TYPE,
    val categoryId: String = EMPTY,
    val paymentMethodId: String = EMPTY,
    val profilePic: String = EMPTY,
    val startDestination: String = EMPTY,
    val theme: String = DefaultValues.DEFAULT_THEME,
    val isAppLockEnabled: Boolean = true,
    val authMethod: String = DefaultValues.DEFAULT_AUTH_METHOD,
    val pinCode: String = DefaultValues.DEFAULT_PIN_CODE,
    val autoLockDuration: String = DefaultValues.DEFAULT_AUTO_LOCK_DURATION
)

@Singleton
class UserPreferencesManager @Inject constructor(
    private val sharedPref: SharedPref
) {

    private val _userPreferences = MutableStateFlow(loadPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        return UserPreferences(
            name = sharedPref.getString(SharedPrefConstants.KEY_NAME, EMPTY) ?: EMPTY,
            email = sharedPref.getString(SharedPrefConstants.KEY_EMAIL, EMPTY) ?: EMPTY,
            emailVerified = sharedPref.getBoolean(SharedPrefConstants.KEY_EMAIL_VERIFIED, false),
            currency = sharedPref.getString(
                SharedPrefConstants.KEY_CURRENCY,
                DefaultValues.DEFAULT_CURRENCY
            ) ?: DefaultValues.DEFAULT_CURRENCY,
            timezone = sharedPref.getString(
                SharedPrefConstants.KEY_TIMEZONE,
                DefaultValues.DEFAULT_TIMEZONE
            ) ?: DefaultValues.DEFAULT_TIMEZONE,
            language = sharedPref.getString(
                SharedPrefConstants.KEY_LANGUAGE,
                DefaultValues.DEFAULT_LANGUAGE
            ) ?: DefaultValues.DEFAULT_LANGUAGE,
            dateFormat = sharedPref.getString(
                SharedPrefConstants.KEY_DATE_FORMAT,
                DefaultValues.DEFAULT_DATE_FORMAT
            )
                ?: DefaultValues.DEFAULT_DATE_FORMAT,
            transactionType = sharedPref.getString(
                SharedPrefConstants.KEY_TRANSACTION_TYPE,
                TransactionType.Expense.type
            ) ?: TransactionType.Expense.type,
            categoryId = sharedPref.getString(SharedPrefConstants.KEY_CATEGORY_ID, EMPTY)
                ?: EMPTY,
            paymentMethodId = sharedPref.getString(SharedPrefConstants.KEY_PAYMENT_METHOD_ID, EMPTY)
                ?: EMPTY,
            profilePic = sharedPref.getString(SharedPrefConstants.KEY_PROFILE_PIC, EMPTY)
                ?: EMPTY,
            startDestination = sharedPref.getString(
                SharedPrefConstants.KEY_START_DESTINATION,
                Route.Home.route
            )
                ?: Route.Home.route,
            theme = sharedPref.getString(
                SharedPrefConstants.KEY_THEME,
                ThemeOption.SYSTEM.name
            )
                ?: ThemeOption.SYSTEM.name,
            isAppLockEnabled = sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_APP_LOCK_ENABLED,
                true
            ),
            authMethod = sharedPref.getString(
                SharedPrefConstants.KEY_AUTH_METHOD,
                DefaultValues.DEFAULT_AUTH_METHOD
            ) ?: DefaultValues.DEFAULT_AUTH_METHOD,
            pinCode = sharedPref.getString(
                SharedPrefConstants.KEY_PIN_CODE,
                DefaultValues.DEFAULT_PIN_CODE
            ) ?: DefaultValues.DEFAULT_PIN_CODE,
            autoLockDuration = sharedPref.getString(
                SharedPrefConstants.KEY_AUTO_LOCK_DURATION,
                DefaultValues.DEFAULT_AUTO_LOCK_DURATION
            ) ?: DefaultValues.DEFAULT_AUTO_LOCK_DURATION
        )
    }

    fun updateName(name: String) {
        sharedPref.putString(SharedPrefConstants.KEY_NAME, name)
        _userPreferences.value = _userPreferences.value.copy(name = name)
    }

    fun updateProfilePic(profilePic: String) {
        sharedPref.putString(SharedPrefConstants.KEY_PROFILE_PIC, profilePic)
        _userPreferences.value = _userPreferences.value.copy(profilePic = profilePic)
    }

    fun updateEmail(email: String) {
        sharedPref.putString(SharedPrefConstants.KEY_EMAIL, email)
        _userPreferences.value = _userPreferences.value.copy(email = email)
    }

    fun updateEmailVerified(emailVerified: Boolean) {
        sharedPref.putBoolean(SharedPrefConstants.KEY_EMAIL_VERIFIED, emailVerified)
        _userPreferences.value = _userPreferences.value.copy(emailVerified = emailVerified)
    }

    fun updateCurrency(currency: String) {
        sharedPref.putString(SharedPrefConstants.KEY_CURRENCY, currency)
        _userPreferences.value = _userPreferences.value.copy(currency = currency)
    }

    fun updateTimezone(timezone: String) {
        sharedPref.putString(SharedPrefConstants.KEY_TIMEZONE, timezone)
        _userPreferences.value = _userPreferences.value.copy(timezone = timezone)
    }

    fun updateLanguage(language: String) {
        sharedPref.putString(SharedPrefConstants.KEY_LANGUAGE, language)
        _userPreferences.value = _userPreferences.value.copy(language = language)
    }

    fun updateDateFormat(dateFormat: String) {
        sharedPref.putString(SharedPrefConstants.KEY_DATE_FORMAT, dateFormat)
        _userPreferences.value = _userPreferences.value.copy(dateFormat = dateFormat)
    }

    fun updateTransactionType(transactionType: String) {
        sharedPref.putString(SharedPrefConstants.KEY_TRANSACTION_TYPE, transactionType)
        _userPreferences.value = _userPreferences.value.copy(transactionType = transactionType)
    }

    fun updateCategoryId(categoryId: String) {
        sharedPref.putString(SharedPrefConstants.KEY_CATEGORY_ID, categoryId)
        _userPreferences.value = _userPreferences.value.copy(categoryId = categoryId)
    }

    fun updatePaymentMethodId(paymentMethodId: String) {
        sharedPref.putString(SharedPrefConstants.KEY_PAYMENT_METHOD_ID, paymentMethodId)
        _userPreferences.value = _userPreferences.value.copy(paymentMethodId = paymentMethodId)
    }

    fun updateStartDestination(startDestination: String) {
        sharedPref.putString(SharedPrefConstants.KEY_START_DESTINATION, startDestination)
        _userPreferences.value = _userPreferences.value.copy(startDestination = startDestination)
    }

    fun updateTheme(theme: ThemeOption) {
        sharedPref.putString(SharedPrefConstants.KEY_THEME, theme.name)
        _userPreferences.value = _userPreferences.value.copy(theme = theme.name)
    }

    fun updateAppLockEnabled(enabled: Boolean) {
        sharedPref.putBoolean(SharedPrefConstants.KEY_IS_APP_LOCK_ENABLED, enabled)
        if (!enabled) {
            sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L)
        }
        _userPreferences.value = _userPreferences.value.copy(isAppLockEnabled = enabled)
    }

    fun updateAutoLockDuration(duration: String) {
        sharedPref.putString(SharedPrefConstants.KEY_AUTO_LOCK_DURATION, duration)
        _userPreferences.value = _userPreferences.value.copy(autoLockDuration = duration)
    }

    fun clearPreferences() {
        sharedPref.removeKey(SharedPrefConstants.KEY_NAME)
        sharedPref.removeKey(SharedPrefConstants.KEY_EMAIL)
        sharedPref.removeKey(SharedPrefConstants.KEY_EMAIL_VERIFIED)
        sharedPref.removeKey(SharedPrefConstants.KEY_TIMEZONE)
        sharedPref.removeKey(SharedPrefConstants.KEY_LANGUAGE)
        sharedPref.removeKey(SharedPrefConstants.KEY_DATE_FORMAT)
        sharedPref.removeKey(SharedPrefConstants.KEY_TRANSACTION_TYPE)
        sharedPref.removeKey(SharedPrefConstants.KEY_CATEGORY_ID)
        sharedPref.removeKey(SharedPrefConstants.KEY_PAYMENT_METHOD_ID)
        sharedPref.removeKey(SharedPrefConstants.KEY_START_DESTINATION)
        sharedPref.removeKey(SharedPrefConstants.KEY_THEME)
        sharedPref.removeKey(SharedPrefConstants.KEY_IS_APP_LOCK_ENABLED)
        sharedPref.removeKey(SharedPrefConstants.KEY_AUTH_METHOD)
        sharedPref.removeKey(SharedPrefConstants.KEY_PIN_CODE)
        sharedPref.removeKey(SharedPrefConstants.KEY_AUTO_LOCK_DURATION)
        sharedPref.removeKey(SharedPrefConstants.KEY_ACCESS_TOKEN)
        sharedPref.removeKey(SharedPrefConstants.KEY_REFRESH_TOKEN)
        sharedPref.removeKey(SharedPrefConstants.KEY_PROFILE_PIC)
        sharedPref.removeKey(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP)
        _userPreferences.value = UserPreferences()
    }
}
