package com.kazumaproject.tenkey

import com.kazumaproject.core.domain.state.InputMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeStateNumberToggleTest {

    @Test
    fun japaneseModeShowsNumberIconAndTogglesToNumberAndBack() {
        // 日本語モード表示中は 123 アイコン、タップで数字モードへ遷移できる
        assertEquals(
            ThreeStateNumberToggle.PreviousKeyIcon.NUMBER_MODE,
            ThreeStateNumberToggle.resolvePreviousKeyIcon(
                useThreeStateKeyboard = true,
                displayInputMode = InputMode.ModeJapanese,
            ),
        )
        assertTrue(
            ThreeStateNumberToggle.shouldEnterNumberMode(
                useThreeStateKeyboard = true,
                currentInputMode = InputMode.ModeJapanese,
            ),
        )
        assertFalse(
            ThreeStateNumberToggle.shouldReturnFromNumberMode(
                useThreeStateKeyboard = true,
                currentInputMode = InputMode.ModeJapanese,
            ),
        )

        // 数字モード表示中は ↺ (UNDO) アイコン、タップで元のモードへ戻れる
        assertEquals(
            ThreeStateNumberToggle.PreviousKeyIcon.UNDO,
            ThreeStateNumberToggle.resolvePreviousKeyIcon(
                useThreeStateKeyboard = true,
                displayInputMode = InputMode.ModeNumber,
            ),
        )
        assertFalse(
            ThreeStateNumberToggle.shouldEnterNumberMode(
                useThreeStateKeyboard = true,
                currentInputMode = InputMode.ModeNumber,
            ),
        )
        assertTrue(
            ThreeStateNumberToggle.shouldReturnFromNumberMode(
                useThreeStateKeyboard = true,
                currentInputMode = InputMode.ModeNumber,
            ),
        )
    }

    @Test
    fun englishModeShowsNumberIconAndAllowsEnteringNumberMode() {
        assertEquals(
            ThreeStateNumberToggle.PreviousKeyIcon.NUMBER_MODE,
            ThreeStateNumberToggle.resolvePreviousKeyIcon(
                useThreeStateKeyboard = true,
                displayInputMode = InputMode.ModeEnglish,
            ),
        )
        assertTrue(
            ThreeStateNumberToggle.shouldEnterNumberMode(
                useThreeStateKeyboard = true,
                currentInputMode = InputMode.ModeEnglish,
            ),
        )
    }

    @Test
    fun twoStateModeAlwaysShowsUndoAndDisablesThreeStateToggle() {
        listOf(
            InputMode.ModeJapanese,
            InputMode.ModeEnglish,
            InputMode.ModeNumber,
        ).forEach { mode ->
            assertEquals(
                ThreeStateNumberToggle.PreviousKeyIcon.UNDO,
                ThreeStateNumberToggle.resolvePreviousKeyIcon(
                    useThreeStateKeyboard = false,
                    displayInputMode = mode,
                ),
            )
            assertFalse(
                ThreeStateNumberToggle.shouldEnterNumberMode(
                    useThreeStateKeyboard = false,
                    currentInputMode = mode,
                ),
            )
            assertFalse(
                ThreeStateNumberToggle.shouldReturnFromNumberMode(
                    useThreeStateKeyboard = false,
                    currentInputMode = mode,
                ),
            )
        }
    }
}
