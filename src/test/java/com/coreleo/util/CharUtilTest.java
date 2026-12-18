package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CharUtilTest {

    @Test
    void cachesAsciiCharacters() {
        assertSame(CharUtil.toCharacterObject('a'), CharUtil.toCharacterObject("abc"));
        assertEquals('é', CharUtil.toCharacterObject('é').charValue());
        assertNull(CharUtil.toCharacterObject((String) null));
        assertNull(CharUtil.toCharacterObject(""));
    }

    @Test
    void convertsToChar() {
        assertEquals('x', CharUtil.toChar(Character.valueOf('x')));
        assertThrows(IllegalArgumentException.class, () -> CharUtil.toChar((Character) null));
        assertEquals('d', CharUtil.toChar((Character) null, 'd'));
        assertEquals('x', CharUtil.toChar(Character.valueOf('x'), 'd'));
        assertEquals('s', CharUtil.toChar("str"));
        assertThrows(IllegalArgumentException.class, () -> CharUtil.toChar(""));
        assertThrows(IllegalArgumentException.class, () -> CharUtil.toChar((String) null));
        assertEquals('d', CharUtil.toChar("", 'd'));
        assertEquals('s', CharUtil.toChar("str", 'd'));
    }

    @Test
    void convertsDigits() {
        assertEquals(7, CharUtil.toIntValue('7'));
        assertThrows(IllegalArgumentException.class, () -> CharUtil.toIntValue('x'));
        assertEquals(-1, CharUtil.toIntValue('x', -1));
        assertEquals(7, CharUtil.toIntValue('7', -1));
        assertEquals(7, CharUtil.toIntValue(Character.valueOf('7')));
        assertThrows(IllegalArgumentException.class, () -> CharUtil.toIntValue((Character) null));
        assertEquals(-1, CharUtil.toIntValue((Character) null, -1));
        assertEquals(-1, CharUtil.toIntValue(Character.valueOf('x'), -1));
        assertEquals(3, CharUtil.toIntValue(Character.valueOf('3'), -1));
    }

    @Test
    void convertsToStrings() {
        for (char c = 0; c < 128; c++) {
            assertEquals(String.valueOf(c), CharUtil.toString(c));
        }
        assertEquals("\u00e9", CharUtil.toString('\u00e9'));
        assertEquals("a", CharUtil.toString(Character.valueOf('a')));
        assertNull(CharUtil.toString((Character) null));
    }

    @Test
    void classifiesCharacters() {
        assertTrue(CharUtil.isAscii('a'));
        assertFalse(CharUtil.isAscii('\u00e9'));
        assertTrue(CharUtil.isAsciiAlpha('a'));
        assertTrue(CharUtil.isAsciiAlpha('Z'));
        assertFalse(CharUtil.isAsciiAlpha('1'));
        assertTrue(CharUtil.isAsciiAlphaUpper('Q'));
        assertFalse(CharUtil.isAsciiAlphaUpper('q'));
        assertTrue(CharUtil.isAsciiAlphaLower('q'));
        assertFalse(CharUtil.isAsciiAlphaLower('Q'));
        assertTrue(CharUtil.isAsciiNumeric('5'));
        assertFalse(CharUtil.isAsciiNumeric('a'));
        assertTrue(CharUtil.isAsciiAlphanumeric('5'));
        assertTrue(CharUtil.isAsciiAlphanumeric('a'));
        assertFalse(CharUtil.isAsciiAlphanumeric('-'));
    }
}
