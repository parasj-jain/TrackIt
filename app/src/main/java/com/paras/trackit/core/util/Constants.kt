package com.paras.trackit.core.util

import com.paras.trackit.BuildConfig
import com.paras.trackit.R

object RoutePath {
    const val NONE_PATH = "none"
    const val SPLASH_PATH = "splash"
    const val LOGIN_PATH = "login"
    const val FORGOT_PASSWORD_PATH = "forgot_password"
    const val REGISTER_PATH = "register"
    const val ONBOARDING_PATH = "onboarding"
    const val HOME_PATH = "home"
    const val DASHBOARD_PATH = "dashboard"
    const val INSIGHT_PATH = "insights"
    const val PROFILE_PATH = "profile"
    const val ADD_TRANSACTION_PATH = "transaction/create"
    const val EDIT_TRANSACTION_PATH = "transaction/{transactionId}/edit"
    const val TRANSACTION_LIST_PATH = "transaction_list"
    const val TRANSACTION_DETAIL_PATH = "transaction/{transactionId}"
    const val CREATE_CATEGORY_PATH = "category/create"
    const val CATEGORY_LIST_PATH = "categories"
    const val CATEGORY_DETAILS_PATH = "category/{categoryId}"
    const val CATEGORY_EDIT_PATH = "category/{categoryId}/edit"
    const val ADD_PAYMENT_METHOD = "paymentMethod/create"
    const val EDIT_PAYMENT_METHOD = "paymentMethod/{paymentMethodId}/edit"
    const val PAYMENT_METHOD_LIST_PATH = "paymentMethods"
    const val PAYMENT_METHOD_DETAIL = "paymentMethods/{paymentMethodId}"
    const val TAG_LIST_PATH = "tags"
    const val TAG_DETAILS_PATH = "tags/{tagId}/{tagName}"
    const val CREATE_BUDGET_PATH = "budget/create"
    const val EDIT_BUDGET_PATH = "budget/{budgetId}/edit"
    const val BUDGET_LIST_PATH = "budgets"
    const val BUDGET_DETAIL_PATH = "budget/{budgetId}"
    const val PREFERENCE_PATH = "preference"
    const val APPEARANCE_PATH = "appearance"
    const val SECURITY_PATH = "security"
    const val CHANGE_PASSWORD_PATH = "change_password"
    const val FAQ_PATH = "faq"
    const val HELP_SUPPORT_PATH = "help_support"
    const val ABOUT_PATH = "about"
}

sealed class PaymentMethodType(val type: String, val name: String, val iconResId: Int?) {
     object Cash : PaymentMethodType("CASH", "Cash", null)
     object BankAccount : PaymentMethodType("BANK_ACCOUNT", "Bank Account", null)
     object CreditCard : PaymentMethodType("CREDIT_CARD", "Credit Card", null)
     object DebitCard : PaymentMethodType("DEBIT_CARD", "Debit Card", null)
     object Upi : PaymentMethodType("UPI", "UPI", null)
     object Wallet : PaymentMethodType("WALLET", "Wallet", null)
}

fun PaymentMethodType.getDisplayNameResId(): Int {
    return when (this) {
        PaymentMethodType.CreditCard -> R.string.credit_card_type
        PaymentMethodType.DebitCard -> R.string.debit_card_type
        PaymentMethodType.BankAccount -> R.string.bank_account_type
        PaymentMethodType.Upi -> R.string.upi_type
        PaymentMethodType.Wallet -> R.string.wallet_type
        PaymentMethodType.Cash -> R.string.cash_type
    }
}

fun getPaymentType(type: String): PaymentMethodType {
    return when (type) {
        PaymentMethodType.CreditCard.type -> PaymentMethodType.CreditCard
        PaymentMethodType.DebitCard.type -> PaymentMethodType.DebitCard
        PaymentMethodType.BankAccount.type -> PaymentMethodType.BankAccount
        PaymentMethodType.Upi.type -> PaymentMethodType.Upi
        PaymentMethodType.Wallet.type -> PaymentMethodType.Wallet
        else -> PaymentMethodType.Cash
    }
}

object APIConstants {
    const val BASE_URL = BuildConfig.BASE_URL
    const val HEADER_AUTHORIZATION = "Authorization"
    const val CONST_BEARER_WITH_SPACE = "Bearer "
}

object ValueConstants {

    const val VALUE_EXPENSE = "EXPENSE"
    const val VALUE_INCOME = "INCOME"

}

object SharedPrefConstants {
    const val KEY_IS_ONBOARDING_SCREEN_SHOWN = "isOnboardingScreenShown"
    const val KEY_IS_USER_LOGGED_IN = "isUserLoggedIn"
    const val KEY_ACCESS_TOKEN = "accessToken"
    const val KEY_REFRESH_TOKEN = "refresh_token"

    const val KEY_NAME = "SP_name"
    const val KEY_PROFILE_PIC = "SP_profilePic"
    const val KEY_EMAIL = "SP_email"
    const val KEY_EMAIL_VERIFIED = "SP_emailVerified"
    const val KEY_CURRENCY = "SP_currency"
    const val KEY_TIMEZONE = "SP_timezone"
    const val KEY_LANGUAGE = "SP_language"
    const val KEY_DATE_FORMAT = "SP_dateFormat"
    const val KEY_TRANSACTION_TYPE = "SP_transactionType"
    const val KEY_CATEGORY_ID = "SP_categoryId"
    const val KEY_PAYMENT_METHOD_ID = "SP_paymentMethodId"
    const val KEY_START_DESTINATION = "SP_startDestination"
    const val KEY_THEME = "SP_theme"
    const val KEY_IS_APP_LOCK_ENABLED = "SP_isAppLockEnabled"
    const val KEY_AUTH_METHOD = "SP_authMethod"
    const val KEY_PIN_CODE = "SP_pinCode"
    const val KEY_AUTO_LOCK_DURATION = "SP_autoLockDuration"
    const val KEY_BACKGROUND_TIMESTAMP = "SP_backgroundTimestamp"
}

sealed class InsightPeriod(val period: String) {
    object Weekly : InsightPeriod("WEEKLY")
    object Monthly : InsightPeriod("MONTHLY")
    object Yearly : InsightPeriod("YEARLY")
}

const val EMPTY = ""

sealed class Currency(val currency: String, val currencyName: String, val currencySymbol: String) {
    object USD : Currency("USD", "US Dollar", "$")
    object EUR : Currency("EUR", "Euro", "€")
    object GBP : Currency("GBP", "British Pound", "£")
    object JPY : Currency("JPY", "Japanese Yen", "¥")
    object INR : Currency("INR", "Indian Rupee", "₹")
}

val appCurrencies: List<Currency> =
    listOf(Currency.USD, Currency.EUR, Currency.GBP, Currency.JPY, Currency.INR)

sealed class Language(val languageCode: String, val languageName: String) {
    object English : Language("en", "English")
    object Hindi : Language("hi", "हिंदी")
    object Bangali : Language("bn", "বাংলা")
    object Marathi : Language("mr", "मराठी")
    object Tamil : Language("ta", "தமிழ்")
}

val appLanguages =
    listOf(Language.English, Language.Hindi, Language.Bangali, Language.Marathi, Language.Tamil)
val dateFormats = listOf("dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd", "dd MMM yyyy", "MMM dd, yyyy")

object TestValues {
    const val TEST_UPI_ID = "example@upi"
}

object ValidationConstants {
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_PASSWORD_LENGTH = 20
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 50
    val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
}

object DefaultValues {
    const val DEFAULT_CURRENCY = "INR"
    const val DEFAULT_TIMEZONE = "UTC"
    const val DEFAULT_LANGUAGE = "en"
    const val DEFAULT_DATE_FORMAT = "dd/MM/yyyy"
    const val DEFAULT_TRANSACTION_TYPE = "EXPENSE"
    const val DEFAULT_THEME = "SYSTEM"
    const val DEFAULT_AUTH_METHOD = "PIN"
    const val DEFAULT_PIN_CODE = "1234"
    const val DEFAULT_AUTO_LOCK_DURATION = "After 5 minutes"
}