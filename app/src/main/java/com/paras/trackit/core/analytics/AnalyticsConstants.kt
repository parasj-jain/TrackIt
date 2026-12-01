package com.paras.trackit.core.analytics

object AnalyticsEvents {
    const val SCREEN_VIEW = "screen_view"
    const val SCREEN_CLICKED = "screen_clicked"
}

object AnalyticsParams {
    const val SCREEN_NAME = "screen_name"
    const val SCREEN_CLASS = "screen_class"
    const val ACTION = "action"
    const val COMPONENT_TYPE = "component_type"
    const val COMPONENT_NAME = "component_name"

    // Device information
    const val DEVICE_MANUFACTURER = "device_manufacturer"
    const val DEVICE_MODEL = "device_model"
    const val DEVICE_BRAND = "device_brand"
    const val ANDROID_VERSION = "android_version"
    const val SDK_VERSION = "sdk_version"
    const val APP_VERSION = "app_version"
    const val APP_BUILD_NUMBER = "app_build_number"
    const val DEVICE_TYPE = "device_type"

    // Network information
    const val NETWORK_TYPE = "network_type"
    const val NETWORK_CONNECTED = "network_connected"

    // Application information
    const val APP_ENVIRONMENT = "app_environment"

    // User information
    const val USER_STATUS = "user_status"
}

object AnalyticsComponentType {
    const val BUTTON = "button"
    const val ICON_BUTTON = "icon_button"
    const val MENU_ITEM = "menu_item"
    const val DIALOG_BUTTON = "dialog_button"
    const val BOTTOM_SHEET_ACTION = "bottom_sheet_action"
    const val TAB = "tab"
    const val CARD = "card"
    const val FAB = "fab"
    const val TOGGLE = "toggle"
    const val CHIP = "chip"
}

object AnalyticsScreenNames {
    const val HOME_SCREEN = "home_screen"
    const val DASHBOARD_SCREEN = "dashboard_screen"
    const val TRANSACTION_LIST_SCREEN = "transaction_list_screen"
    const val ADD_TRANSACTION_SCREEN = "add_transaction_screen"
    const val EDIT_TRANSACTION_SCREEN = "edit_transaction_screen"
    const val TRANSACTION_DETAIL_SCREEN = "transaction_detail_screen"
    const val CATEGORY_LIST_SCREEN = "category_list_screen"
    const val CREATE_CATEGORY_SCREEN = "create_category_screen"
    const val EDIT_CATEGORY_SCREEN = "edit_category_screen"
    const val CATEGORY_DETAIL_SCREEN = "category_detail_screen"
    const val BUDGET_LIST_SCREEN = "budget_list_screen"
    const val CREATE_BUDGET_SCREEN = "create_budget_screen"
    const val EDIT_BUDGET_SCREEN = "edit_budget_screen"
    const val BUDGET_DETAIL_SCREEN = "budget_detail_screen"
    const val PAYMENT_METHOD_LIST_SCREEN = "payment_method_list_screen"
    const val CREATE_PAYMENT_METHOD_SCREEN = "create_payment_method_screen"
    const val EDIT_PAYMENT_METHOD_SCREEN = "edit_payment_method_screen"
    const val PAYMENT_METHOD_DETAIL_SCREEN = "payment_method_detail_screen"
    const val TAG_LIST_SCREEN = "tag_list_screen"
    const val TAG_DETAIL_SCREEN = "tag_detail_screen"
    const val INSIGHT_SCREEN = "insight_screen"
    const val PROFILE_SCREEN = "profile_screen"
    const val SPLASH_SCREEN = "splash_screen"
    const val LOGIN_SCREEN = "login_screen"
    const val REGISTER_SCREEN = "register_screen"
    const val FORGOT_PASSWORD_SCREEN = "forgot_password_screen"
    const val ONBOARDING_SCREEN = "onboarding_screen"
    const val PREFERENCE_SCREEN = "preference_screen"
    const val APPEARANCE_SCREEN = "appearance_screen"
    const val SECURITY_SCREEN = "security_screen"
    const val CHANGE_PASSWORD_SCREEN = "change_password_screen"
    const val FAQ_SCREEN = "faq_screen"
    const val HELP_SUPPORT_SCREEN = "help_support_screen"
    const val ABOUT_SCREEN = "about_screen"
}

object AnalyticsScreenClasses {
    const val HOME_SCREEN = "HomeScreen"
    const val DASHBOARD_SCREEN = "DashboardScreen"
    const val TRANSACTION_LIST_SCREEN = "TransactionListScreen"
    const val TRANSACTION_ADD_EDIT_SCREEN = "TransactionAddEditScreen"
    const val TRANSACTION_DETAIL_SCREEN = "TransactionDetailScreen"
    const val CATEGORY_LIST_SCREEN = "CategoryListScreen"
    const val CREATE_EDIT_CATEGORY_SCREEN = "CreateEditCategoryScreen"
    const val CATEGORY_DETAIL_SCREEN = "CategoryDetailScreen"
    const val BUDGET_LIST_SCREEN = "BudgetListScreen"
    const val CREATE_BUDGET_SCREEN = "CreateBudgetScreen"
    const val BUDGET_DETAIL_SCREEN = "BudgetDetailScreen"
    const val PAYMENT_METHOD_LIST_SCREEN = "PaymentMethodListScreen"
    const val PAYMENT_METHOD_CREATE_EDIT_SCREEN = "PaymentMethodCreateEditScreen"
    const val PAYMENT_METHOD_DETAIL_SCREEN = "PaymentMethodDetailScreen"
    const val TAG_LIST_SCREEN = "TagListScreen"
    const val TAG_DETAIL_SCREEN = "TagDetailScreen"
    const val INSIGHT_SCREEN = "InsightScreen"
    const val PROFILE_SCREEN = "ProfileScreen"
    const val SPLASH_SCREEN = "SplashScreen"
    const val LOGIN_SCREEN = "LoginScreen"
    const val REGISTER_SCREEN = "RegisterScreen"
    const val FORGOT_PASSWORD_SCREEN = "ForgotPasswordScreen"
    const val ONBOARDING_SCREEN = "OnboardingScreen"
    const val PREFERENCE_SCREEN = "PreferenceScreen"
    const val APPEARANCE_SCREEN = "AppearanceScreen"
    const val SECURITY_SCREEN = "SecurityScreen"
    const val CHANGE_PASSWORD_SCREEN = "ChangePasswordScreen"
    const val FAQ_SCREEN = "FaqScreen"
    const val HELP_SUPPORT_SCREEN = "HelpSupportScreen"
    const val ABOUT_SCREEN = "AboutScreen"
}
