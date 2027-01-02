package com.kazumaproject.core.domain.key

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SimejiFlickLayoutTest {

    @Test
    fun japaneseLayoutMatchesSimeji() {
        assertEquals('や', KeyInfo.KeyYAJapanese.tap)
        assertEquals('（', KeyInfo.KeyYAJapanese.flickLeft)
        assertEquals('ゆ', KeyInfo.KeyYAJapanese.flickTop)
        assertEquals('）', KeyInfo.KeyYAJapanese.flickRight)
        assertEquals('よ', KeyInfo.KeyYAJapanese.flickBottom)

        assertEquals('わ', KeyInfo.KeyWAJapanese.tap)
        assertEquals('を', KeyInfo.KeyWAJapanese.flickLeft)
        assertEquals('ん', KeyInfo.KeyWAJapanese.flickTop)
        assertEquals('ー', KeyInfo.KeyWAJapanese.flickRight)
        assertNull(KeyInfo.KeyWAJapanese.flickBottom)

        assertEquals('、', KeyInfo.KeyKigouJapanese.tap)
        assertEquals('。', KeyInfo.KeyKigouJapanese.flickLeft)
        assertEquals('？', KeyInfo.KeyKigouJapanese.flickTop)
        assertEquals('！', KeyInfo.KeyKigouJapanese.flickRight)
        assertNull(KeyInfo.KeyKigouJapanese.flickBottom)
    }

    @Test
    fun englishLayoutMatchesSimeji() {
        assertEquals('@', KeyInfo.Key1English.tap)
        assertEquals('/', KeyInfo.Key1English.flickLeft)
        assertEquals(':', KeyInfo.Key1English.flickTop)
        assertEquals('_', KeyInfo.Key1English.flickRight)
        assertEquals('1', KeyInfo.Key1English.flickBottom)

        assertEquals('\'', KeyInfo.Key0English.tap)
        assertEquals('"', KeyInfo.Key0English.flickLeft)
        assertEquals('&', KeyInfo.Key0English.flickTop)
        assertEquals('-', KeyInfo.Key0English.flickRight)
        assertEquals('0', KeyInfo.Key0English.flickBottom)

        assertEquals(',', KeyInfo.KeyKigouEnglish.tap)
        assertEquals('.', KeyInfo.KeyKigouEnglish.flickLeft)
        assertEquals('?', KeyInfo.KeyKigouEnglish.flickTop)
        assertEquals('!', KeyInfo.KeyKigouEnglish.flickRight)
        assertEquals(';', KeyInfo.KeyKigouEnglish.flickBottom)
    }

    @Test
    fun numberLayoutMatchesSimeji() {
        val numberKeys = listOf(
            '1' to KeyInfo.Key1Number,
            '2' to KeyInfo.Key2Number,
            '3' to KeyInfo.Key3Number,
            '4' to KeyInfo.Key4Number,
            '5' to KeyInfo.Key5Number,
            '6' to KeyInfo.Key6Number,
            '7' to KeyInfo.Key7Number,
            '8' to KeyInfo.Key8Number,
            '9' to KeyInfo.Key9Number,
        )
        numberKeys.forEach { (digit, keyInfo) ->
            assertEquals(digit, keyInfo.tap)
            assertNull(keyInfo.flickLeft)
            assertNull(keyInfo.flickTop)
            assertNull(keyInfo.flickRight)
            assertNull(keyInfo.flickBottom)
        }

        assertEquals('@', KeyInfo.KeyDakutenSmallNumber.tap)
        assertEquals('&', KeyInfo.KeyDakutenSmallNumber.flickLeft)
        assertEquals('~', KeyInfo.KeyDakutenSmallNumber.flickTop)
        assertEquals('…', KeyInfo.KeyDakutenSmallNumber.flickRight)
        assertNull(KeyInfo.KeyDakutenSmallNumber.flickBottom)

        assertEquals('0', KeyInfo.Key0Number.tap)
        assertEquals('+', KeyInfo.Key0Number.flickLeft)
        assertEquals('=', KeyInfo.Key0Number.flickTop)
        assertEquals('%', KeyInfo.Key0Number.flickRight)
        assertNull(KeyInfo.Key0Number.flickBottom)

        assertEquals('#', KeyInfo.KeyKigouNumber.tap)
        assertEquals('.', KeyInfo.KeyKigouNumber.flickLeft)
        assertEquals('^', KeyInfo.KeyKigouNumber.flickTop)
        assertEquals(',', KeyInfo.KeyKigouNumber.flickRight)
        assertNull(KeyInfo.KeyKigouNumber.flickBottom)
    }
}
