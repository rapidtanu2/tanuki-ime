package com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.keyboard_size_landscape_setting

import com.kazumaproject.markdownhelperkeyboard.R
import com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.keyboard_size_setting.KeyboardSettingFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KeyboardSizeLandscapeFragment : KeyboardSettingFragment() {
    override val isLandscape: Boolean = true
    override val layoutResId: Int = R.layout.fragment_keyboardsize_landscape
    override val directInputActionId: Int =
        R.id.action_keyboardSizeLandscapeFragment_to_keyboardSizeDirectInputFragment
}
