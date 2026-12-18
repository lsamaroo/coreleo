package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class BooleanUtilTest {

    @Test
    void trueWords() {
        for (final String word : new String[] { "true", "TRUE", " t ", "1", "Y", "yes", " Yes " }) {
            assertTrue(BooleanUtil.toBoolean((Object) word), word);
            assertTrue(BooleanUtil.isTrue(word), word);
            assertFalse(BooleanUtil.isFalse(word), word);
        }
    }

    @Test
    void everythingElseIsFalse() {
        for (final String word : new String[] { "false", "0", "n", "no", "", "maybe" }) {
            assertFalse(BooleanUtil.toBoolean((Object) word), word);
            assertTrue(BooleanUtil.isFalse(word), word);
        }
        assertTrue(BooleanUtil.isFalse(null));
        assertFalse(BooleanUtil.isTrue(null));
    }

    @Test
    void convertsBooleansAndObjects() {
        assertTrue(BooleanUtil.toBoolean(Boolean.TRUE));
        assertFalse(BooleanUtil.toBoolean((Object) Boolean.FALSE));
        assertThrows(IllegalArgumentException.class, () -> BooleanUtil.toBoolean((Boolean) null));
        assertThrows(IllegalArgumentException.class, () -> BooleanUtil.toBoolean((Object) null));
    }

    @Test
    void usesDefaultsForNull() {
        assertTrue(BooleanUtil.toBoolean((Object) null, true));
        assertFalse(BooleanUtil.toBoolean((Object) null, false));
        assertTrue(BooleanUtil.toBoolean((Object) "yes", false));
        assertTrue(BooleanUtil.toBoolean((Object) null, Boolean.TRUE));
        assertTrue(BooleanUtil.toBoolean((Object) "yes", Boolean.FALSE));
        assertFalse(BooleanUtil.toBoolean((Object) "no", Boolean.TRUE));
        assertThrows(IllegalArgumentException.class, () -> BooleanUtil.toBoolean((Object) "yes", (Boolean) null));
    }

    @Test
    void convertsToBooleanObjects() {
        assertSame(Boolean.TRUE, BooleanUtil.toBooleanObject(true));
        assertSame(Boolean.FALSE, BooleanUtil.toBooleanObject(false));
        assertSame(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) Boolean.TRUE));
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) "y"));
        assertThrows(IllegalArgumentException.class, () -> BooleanUtil.toBooleanObject((Object) null));

        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) null, true));
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) "y", false));
        assertEquals(Boolean.FALSE, BooleanUtil.toBooleanObject((Object) "n", true));
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) null, Boolean.TRUE));
        assertNull(BooleanUtil.toBooleanObject((Object) null, (Boolean) null));
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObject((Object) "y", Boolean.FALSE));
    }

    @Test
    void comparesBooleans() {
        assertTrue(BooleanUtil.isEqual(Boolean.TRUE, true));
        assertFalse(BooleanUtil.isEqual(Boolean.TRUE, false));
        assertFalse(BooleanUtil.isEqual(null, true));
        assertTrue(BooleanUtil.isEqual(Boolean.TRUE, Boolean.TRUE));
        assertFalse(BooleanUtil.isEqual(Boolean.TRUE, (Boolean) null));
        assertTrue(BooleanUtil.isNotEqual(Boolean.TRUE, false));
        assertFalse(BooleanUtil.isNotEqual(Boolean.TRUE, true));
        assertTrue(BooleanUtil.isNotEqual(Boolean.TRUE, Boolean.FALSE));
        assertTrue(BooleanUtil.isNotEqual(null, Boolean.FALSE));
    }

    @Test
    void legacyYesNoConversions() {
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObjectIgnoreCaseYesNoYN(" YES "));
        assertEquals(Boolean.TRUE, BooleanUtil.toBooleanObjectIgnoreCaseYesNoYN("y"));
        assertEquals(Boolean.FALSE, BooleanUtil.toBooleanObjectIgnoreCaseYesNoYN("true"));
        assertEquals(Boolean.FALSE, BooleanUtil.toBooleanObjectIgnoreCaseYesNoYN(null));
        assertTrue(BooleanUtil.toBooleanIgnoreCaseYesNoYN("Yes"));
        assertFalse(BooleanUtil.toBooleanIgnoreCaseYesNoYN("no"));
    }

    @Test
    void formatsBooleans() {
        assertTrue(BooleanUtil.isTrueFalseString("TRUE"));
        assertTrue(BooleanUtil.isTrueFalseString("false"));
        assertFalse(BooleanUtil.isTrueFalseString("yes"));
        assertFalse(BooleanUtil.isTrueFalseString(" "));
        assertFalse(BooleanUtil.isTrueFalseString(null));

        assertEquals("Yes", BooleanUtil.toStringYesNo(Boolean.TRUE));
        assertEquals("No", BooleanUtil.toStringYesNo(Boolean.FALSE));
        assertEquals("No", BooleanUtil.toStringYesNo((Boolean) null));
        assertEquals("Yes", BooleanUtil.toStringYesNo(true));
        assertEquals("No", BooleanUtil.toStringYesNo(false));
        assertEquals("Y", BooleanUtil.toStringYN(Boolean.TRUE));
        assertEquals("N", BooleanUtil.toStringYN(Boolean.FALSE));
        assertEquals("N", BooleanUtil.toStringYN((Boolean) null));
        assertEquals("Y", BooleanUtil.toStringYN(true));
        assertEquals("N", BooleanUtil.toStringYN(false));
    }
}
