package com.kazumaproject.tenkey

import com.kazumaproject.core.domain.state.InputMode

/**
 * 3状態キーボード（日本語 / 英語 / 数字）における左列 `123⇔↺` キー
 * （[com.kazumaproject.core.domain.key.Key.SideKeyPreviousChar]）の状態遷移と
 * 表示アイコン判定を扱う純粋ロジック。
 */
internal object ThreeStateNumberToggle {

    enum class PreviousKeyIcon {
        NUMBER_MODE,
        UNDO,
    }

    fun shouldEnterNumberMode(
        useThreeStateKeyboard: Boolean,
        currentInputMode: InputMode,
    ): Boolean = useThreeStateKeyboard && currentInputMode != InputMode.ModeNumber

    fun shouldReturnFromNumberMode(
        useThreeStateKeyboard: Boolean,
        currentInputMode: InputMode,
    ): Boolean = useThreeStateKeyboard && currentInputMode == InputMode.ModeNumber

    fun resolvePreviousKeyIcon(
        useThreeStateKeyboard: Boolean,
        displayInputMode: InputMode,
    ): PreviousKeyIcon =
        if (useThreeStateKeyboard && displayInputMode != InputMode.ModeNumber) {
            PreviousKeyIcon.NUMBER_MODE
        } else {
            PreviousKeyIcon.UNDO
        }
}
