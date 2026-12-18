package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.junit.jupiter.api.Test;

class RegexUtilTest {

    private static boolean matches(final String glob, final String text) {
        return Pattern.matches(RegexUtil.globToRegex(glob), text);
    }

    @Test
    void starAndQuestionMark() {
        assertTrue(matches("*.txt", "notes.txt"));
        assertTrue(matches("*.txt", ".txt"));
        assertFalse(matches("*.txt", "notes.txt.bak"));
        assertTrue(matches("a?c", "abc"));
        assertFalse(matches("a?c", "ac"));
        assertTrue(matches("", ""));
    }

    @Test
    void regexCharactersAreLiteral() {
        assertTrue(matches("a.b", "a.b"));
        assertFalse(matches("a.b", "axb"));
        assertTrue(matches("(x)+", "(x)+"));
        assertTrue(matches("a|b", "a|b"));
    }

    @Test
    void bracketsAndRanges() {
        assertTrue(matches("file[0-9].log", "file7.log"));
        assertFalse(matches("file[0-9].log", "filex.log"));
        assertTrue(matches("[!a]x", "bx"));
        assertFalse(matches("[!a]x", "ax"));
        assertTrue(matches("[abc]", "b"));
    }

    @Test
    void bracesAlternatives() {
        assertTrue(matches("*.{java,xml}", "A.java"));
        assertTrue(matches("*.{java,xml}", "pom.xml"));
        assertFalse(matches("*.{java,xml}", "a.txt"));
    }

    @Test
    void escapes() {
        assertTrue(matches("a\\*b", "a*b"));
        assertFalse(matches("a\\*b", "axb"));
        assertTrue(matches("a\\?", "a?"));
        assertTrue(matches("\\{x\\}", "{x}"));
        assertTrue(matches("[\\]]", "]"));
        assertTrue(matches("{a\\,b,c}", "a,b"));
        // a backslash before an ordinary character, and a trailing backslash, are literal
        assertTrue(matches("a\\b", "a\\b"));
        assertTrue(matches("a\\", "a\\"));
    }

    @Test
    void unbalancedGroupsAreRejected() {
        assertThrows(PatternSyntaxException.class, () -> RegexUtil.globToRegex("[abc"));
        assertThrows(PatternSyntaxException.class, () -> RegexUtil.globToRegex("{a,b"));
    }

    @Test
    void strayClosersAreLiteral() {
        assertTrue(matches("a]b", "a]b"));
        assertTrue(matches("a}b", "a}b"));
        assertTrue(matches("a,b", "a,b"));
        assertTrue(matches("a-b", "a-b"));
        assertEquals(".*", RegexUtil.globToRegex("*"));
    }
}
