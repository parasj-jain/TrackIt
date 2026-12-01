package com.paras.trackit.presentation.security

import com.paras.trackit.R
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField

data class SecurityState(
    val isAppLockEnabled: Boolean = true,
    val autoLockBottomSheet: DropDownBottomSheetModel = DropDownBottomSheetModel(
        title = FormattedField("", R.string.select_auto_lock_time)
    )
) : UiState

sealed interface SecurityIntent : UiIntent {
    object LoadData : SecurityIntent
    object BackClicked : SecurityIntent
    data class ToggleAppLock(val enabled: Boolean) : SecurityIntent
    object AutoLockClicked : SecurityIntent
    data class SelectAutoLockDuration(val duration: String) : SecurityIntent
    object DismissBottomSheet : SecurityIntent
    object TestDeviceLockClicked : SecurityIntent
    object ChangePasswordClicked : SecurityIntent
}

sealed interface SecurityEffect : UiEffect {
    object NavigateBack : SecurityEffect
    object NavigateToChangePassword : SecurityEffect
    object TriggerDeviceLockPrompt : SecurityEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : SecurityEffect
}
