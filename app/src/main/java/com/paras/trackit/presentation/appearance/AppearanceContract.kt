package com.paras.trackit.presentation.appearance

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField

enum class ThemeOption {
    LIGHT, DARK, SYSTEM
}

data class AppearanceState(
    val isLoadingDialog: Boolean = false,
    val selectedTheme: ThemeOption = ThemeOption.DARK,
    val languageBottomSheet: DropDownBottomSheetModel,
    val homeScreenBottomSheet: DropDownBottomSheetModel
) : UiState

sealed interface AppearanceIntent : UiIntent {
    object LoadData : AppearanceIntent
    object OnBackButtonClicked : AppearanceIntent
    data class SelectTheme(val theme: ThemeOption) : AppearanceIntent
    object LanguageClicked : AppearanceIntent
    data class SelectLanguage(val language: String) : AppearanceIntent
    object HomeScreenClicked : AppearanceIntent
    data class SelectHomeScreen(val homeScreen: String) : AppearanceIntent
    object DismissBottomSheet : AppearanceIntent
}

sealed interface AppearanceEffect : UiEffect {
    object NavigateBack : AppearanceEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : AppearanceEffect
}
