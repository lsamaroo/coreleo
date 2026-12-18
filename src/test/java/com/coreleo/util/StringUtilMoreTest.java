package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Covers the StringUtil methods that StringUtilTest does not reach. */
class StringUtilMoreTest {

    private static final String NULL_STRING = null;
    private static final Object NULL_OBJECT = null;

    @Test
    void createsInstanceForSubclasses() {
        assertTrue(new StringUtil() {
        } instanceof StringUtil);
    }

    @Test
    void replacesCharactersLiterally() {
        assertEquals("a b c", StringUtil.replaceAllCharacters("a-b_c", new char[] { '-', '_' }, " "));
        assertEquals("a,b,c", StringUtil.replaceAllCharacters("a.b.c", new char[] { '.' }, ","));
        assertEquals("a$b", StringUtil.replaceAllCharacters("a-b", new char[] { '-' }, "$"));
    }

    @Test
    void camelCase() {
        assertEquals("thisIsAnExample", StringUtil.underScoreToCamelCase("this_is_an_example", true));
        assertEquals("ThisIsAnExample", StringUtil.underScoreToCamelCase("this_is_an_example", false));
    }

    @Test
    void changesCaseOfOneCharacter() {
        assertEquals("aBC", StringUtil.toLowerCaseCharAt("ABC", 0));
        assertEquals("ABC", StringUtil.toLowerCaseCharAt("ABC", 5));
        assertEquals("ABC", StringUtil.toLowerCaseCharAt("ABC", -1));
        assertEquals("a", StringUtil.toLowerCaseCharAt("A", 0));
        assertEquals("", StringUtil.toLowerCaseCharAt("", 0));
        assertNull(StringUtil.toLowerCaseCharAt(null, 0));
        assertEquals("Abc", StringUtil.capitalize("abc"));
        assertEquals("aBc", StringUtil.toUpperCaseCharAt("abc", 1));
    }

    @Test
    void changesCaseOfWholeValues() {
        assertEquals("ABC", StringUtil.toUpperCase("abc"));
        assertNull(StringUtil.toUpperCase(NULL_STRING));
        assertEquals("ABC", StringUtil.toUpperCase((Object) "abc"));
        assertNull(StringUtil.toUpperCase(NULL_OBJECT));
        assertEquals("abc", StringUtil.toLowerCase((Object) "ABC"));
        assertNull(StringUtil.toLowerCase(NULL_OBJECT));
        assertEquals("Hello World", StringUtil.toProperCase("hello wORLD"));
    }

    @Test
    void toStringHelpers() {
        assertNull(StringUtil.toString(NULL_OBJECT));
        assertEquals("5", StringUtil.toString(5));
        assertEquals("", StringUtil.toStringOrBlankNull(null));
        assertEquals("5", StringUtil.toStringOrBlankNull(5));
        assertEquals("d", StringUtil.toString(NULL_OBJECT, "d"));
        assertEquals("5", StringUtil.toString(5, "d"));
    }

    @Test
    void formatsPhoneNumbers() {
        assertEquals("(212) 344-5555", StringUtil.formatPhoneNumber("2123445555"));
        assertEquals("1 (212) 344-5555", StringUtil.formatPhoneNumber("12123445555"));
        assertEquals("12345", StringUtil.formatPhoneNumber("12345"));
        assertEquals("", StringUtil.formatPhoneNumber(""));
        assertNull(StringUtil.formatPhoneNumber(null));
    }

    @Test
    void truncates() {
        assertEquals("abc", StringUtil.truncate("abcdef", 3));
        assertEquals("ab", StringUtil.truncate("ab", 5));
        assertNull(StringUtil.truncate(null, 5));
    }

    @Test
    void namedParametersAreReplacedLiterally() {
        assertEquals("1 and 1", StringUtil.replaceAllNamedParameter("{a} and {a}", "a", (Object) 1));
        assertEquals("1 and {a}", StringUtil.replaceNamedParameter("{a} and {a}", "a", (Object) 1));
        // a value is text: $ and \ must not act as group references or escapes
        assertEquals("cost $1 \\ end", StringUtil.replaceAllNamedParameter("cost {v} end", "v", "$1 \\"));
        assertEquals("cost $1 \\ end", StringUtil.replaceNamedParameter("cost {v} end", "v", "$1 \\"));
        // a name is text: regex characters in it must not act as a pattern
        assertEquals("x {ab}", StringUtil.replaceAllNamedParameter("{a.} {ab}", "a.", "x"));
        assertEquals("x {ab}", StringUtil.replaceNamedParameter("{a.} {ab}", "a.", "x"));
    }

    @Test
    void validatesPhonesAndPermits() {
        assertTrue(StringUtil.isUSPhone("(212) 344-5555"));
        assertTrue(StringUtil.isUSPhone("2123445555"));
        assertTrue(StringUtil.isUSPhone("1-212-344-5555"));
        assertFalse(StringUtil.isUSPhone("abc"));
        assertFalse(StringUtil.isUSPhone(null));
        assertTrue(StringUtil.isValidDriverPermitId("1234567890"));
        assertTrue(StringUtil.isValidDriverPermitId("123-456-7890"));
        assertFalse(StringUtil.isValidDriverPermitId("12345"));
        assertFalse(StringUtil.isValidDriverPermitId(null));
    }

    @Test
    void repeatsAndPads() {
        assertEquals("ababab", StringUtil.repeat("ab", 3));
        assertEquals("", StringUtil.repeat("ab", 0));
        assertEquals("005", StringUtil.padStringWithCharacter("5", '0', 2, true));
        assertEquals("500", StringUtil.padStringWithCharacter("5", '0', 2, false));
    }

    @Test
    void palindromes() {
        assertTrue(StringUtil.isPalindrome("racecar"));
        assertTrue(StringUtil.isPalindrome(121));
        assertFalse(StringUtil.isPalindrome("abc"));
        assertFalse(StringUtil.isPalindrome(NULL_OBJECT));
    }

    @Test
    void hexDecoding() {
        assertEquals("I Love Java", StringUtil.hexToString("49204c6f7665204a617661"));
        assertEquals("", StringUtil.hexToString(""));
        assertNull(StringUtil.hexToString(null));
    }

    @Test
    void replacesCharactersByPosition() {
        assertEquals("aXcb", StringUtil.replaceFirstCharacter('b', "abcb", "X"));
        assertEquals("abcX", StringUtil.replaceLastCharacter('b', "abcb", "X"));
        assertEquals("a?bX", StringUtil.replaceLastQuestionMark("a?b?", "X"));
        assertEquals("$aX", StringUtil.replaceLastDollarSign("$a$", "X"));
        assertEquals("ab?", StringUtil.deleteFirstQuestionMark("a?b?"));
        assertEquals("ab$", StringUtil.deleteFirstDollarSign("a$b$"));
    }

    @Test
    void replacesFirstQuestionMarkWithAnyType() {
        assertEquals("aXb?", StringUtil.replaceFirstQuestionMark("a?b?", "X"));
        assertEquals("a1b?", StringUtil.replaceFirstQuestionMark("a?b?", (Object) Integer.valueOf(1)));
        assertEquals("a1b?", StringUtil.replaceFirstQuestionMark("a?b?", 1));
        assertEquals("atrueb?", StringUtil.replaceFirstQuestionMark("a?b?", true));
        assertEquals("a1.5b?", StringUtil.replaceFirstQuestionMark("a?b?", 1.5d));
        assertEquals("a2b?", StringUtil.replaceFirstQuestionMark("a?b?", 2L));
        assertEquals("a1.5b?", StringUtil.replaceFirstQuestionMark("a?b?", 1.5f));
        assertEquals("acb?", StringUtil.replaceFirstQuestionMark("a?b?", 'c'));
    }

    @Test
    void replacesFirstDollarSignWithAnyType() {
        assertEquals("aXb$", StringUtil.replaceFirstDollarSign("a$b$", "X"));
        assertEquals("a1b$", StringUtil.replaceFirstDollarSign("a$b$", (Object) Integer.valueOf(1)));
        assertEquals("a1b$", StringUtil.replaceFirstDollarSign("a$b$", 1));
        assertEquals("atrueb$", StringUtil.replaceFirstDollarSign("a$b$", true));
        assertEquals("a1.5b$", StringUtil.replaceFirstDollarSign("a$b$", 1.5d));
        assertEquals("a2b$", StringUtil.replaceFirstDollarSign("a$b$", 2L));
        assertEquals("a1.5b$", StringUtil.replaceFirstDollarSign("a$b$", 1.5f));
        assertEquals("acb$", StringUtil.replaceFirstDollarSign("a$b$", 'c'));
    }

    @Test
    void emptinessChecks() {
        assertTrue(StringUtil.isAnyEmpty("a", " "));
        assertFalse(StringUtil.isAnyEmpty("a", "b"));
        assertTrue(StringUtil.isNotEmpty("a"));
        assertFalse(StringUtil.isNotEmpty(" "));
    }

    @Test
    void containsChecks() {
        assertTrue(StringUtil.containsAny("hello", "x", "ell"));
        assertFalse(StringUtil.containsAny("hello", "x", "y"));
        assertFalse(StringUtil.containsAny(NULL_OBJECT, "x"));
        assertFalse(StringUtil.containsAny("hello", (String[]) null));
        assertTrue(StringUtil.containsAnySubString("hello", "ell"));
        assertTrue(StringUtil.containsSubString((Object) "hello", "ell"));
        assertFalse(StringUtil.containsSubString((Object) "hello", "xyz"));
        assertFalse(StringUtil.containsSubString(NULL_OBJECT, "ell"));
        assertFalse(StringUtil.containsSubString((Object) "hello", NULL_STRING));
        assertTrue(StringUtil.containsAnyIgnoreCase("Hello", "x", "ELL"));
        assertFalse(StringUtil.containsAnyIgnoreCase("Hello", "x"));
        assertFalse(StringUtil.containsAnyIgnoreCase(NULL_OBJECT, "x"));
        assertFalse(StringUtil.containsAnyIgnoreCase("Hello", (String[]) null));
        assertTrue(StringUtil.containsSubStringIgnoreCase((Object) "Hello", "ELL"));
        assertFalse(StringUtil.containsSubStringIgnoreCase(NULL_OBJECT, "ELL"));
        assertTrue(StringUtil.containsSubStringIgnoreCase("Hello", "ELL"));
        assertFalse(StringUtil.containsSubStringIgnoreCase("Hello", NULL_STRING));
    }

    @Test
    void endsWith() {
        assertTrue(StringUtil.endsWith("abc", "bc"));
        assertFalse(StringUtil.endsWith("abc", "ab"));
        assertFalse(StringUtil.endsWith(null, "ab"));
        assertFalse(StringUtil.endsWith("abc", null));
    }

    @Test
    void characterClassChecks() {
        assertTrue(StringUtil.isAlphaNumeric("abc_1"));
        assertFalse(StringUtil.isAlphaNumeric(""));
        assertFalse(StringUtil.isAlphaNumeric(null));

        assertTrue(StringUtil.isAlpha("abc"));
        assertFalse(StringUtil.isAlpha("ab1"));
        assertFalse(StringUtil.isAlpha(null));

        assertTrue(StringUtil.isNumeric("123"));
        assertFalse(StringUtil.isNumeric("12a"));
        assertFalse(StringUtil.isNumeric(null));

        assertTrue(StringUtil.isAlphaAllowSpaces("ab cd"));
        assertFalse(StringUtil.isAlphaAllowSpaces(" "));
        assertFalse(StringUtil.isAlphaAllowSpaces(null));

        assertTrue(StringUtil.isNumericAllowSpaces("12 34"));
        assertFalse(StringUtil.isNumericAllowSpaces("12 a"));
        assertFalse(StringUtil.isNumericAllowSpaces(null));

        assertTrue(StringUtil.isAlphaNumericAllowSpaces("abc 123"));
        assertFalse(StringUtil.isAlphaNumericAllowSpaces(""));
        assertFalse(StringUtil.isAlphaNumericAllowSpaces(null));

        assertTrue(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscore("a-b_c d"));
        assertFalse(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscore("a.b"));
        assertFalse(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscore(null));

        assertTrue(StringUtil.isAlphaNumericAllowHyphenUnderscore("a-b_c"));
        assertFalse(StringUtil.isAlphaNumericAllowHyphenUnderscore("a b"));
        assertFalse(StringUtil.isAlphaNumericAllowHyphenUnderscore(null));

        assertTrue(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscorePeriodComma("a.b, c-d"));
        assertFalse(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscorePeriodComma("a;b"));
        assertFalse(StringUtil.isAlphaNumericAllowSpacesHyphenUnderscorePeriodComma(null));
    }

    @Test
    void textEditing() {
        assertEquals("abcd", StringUtil.dropCharactersFromEnd("abcdef", 2));
        assertEquals("", StringUtil.dropCharactersFromEnd("ab", 2));
        assertEquals("ab", StringUtil.removeSpaces(" a b "));
        assertNull(StringUtil.removeSpaces(null));
        assertEquals("axc", StringUtil.replace("abc", 'b', 'x'));
        assertNull(StringUtil.replace(null, 'b', 'x'));
        assertEquals("a-c", StringUtil.replace("abc", "b", "-"));
    }

    @Test
    void uniqueIds() {
        final String first = StringUtil.getUniqueId();
        assertFalse(StringUtil.isEmpty(first));
        assertNotEquals(first, StringUtil.getUniqueId());
    }

    @Test
    void splitting() {
        assertArrayEquals(new String[] { "a", "b" }, StringUtil.split("a,b", ","));
        assertNull(StringUtil.split(NULL_STRING, ","));
        assertArrayEquals(new String[] { "a", "b" }, StringUtil.split((Object) "a,b", ","));
        assertNull(StringUtil.split(NULL_OBJECT, ","));
    }

    @Test
    void validatesEmailHostAndAddress() {
        assertTrue(StringUtil.isValidEmail("a.b@example.com"));
        assertFalse(StringUtil.isValidEmail("bad"));
        assertFalse(StringUtil.isValidEmail(null));

        assertTrue(StringUtil.isValidHostName("www.example.com"));
        assertFalse(StringUtil.isValidHostName("example"));
        assertFalse(StringUtil.isValidHostName(" "));

        assertTrue(StringUtil.isValidIPAddress("192.168.1.1"));
        assertFalse(StringUtil.isValidIPAddress("256.1.1.1"));
        assertFalse(StringUtil.isValidIPAddress(null));
    }

    @Test
    void equalityChecks() {
        assertTrue(StringUtil.equalsAnyIgnoreCase("A", "b", "a"));
        assertFalse(StringUtil.equalsAnyIgnoreCase("A", "b"));
        assertFalse(StringUtil.equalsAnyIgnoreCase(null, "b"));
        assertFalse(StringUtil.equalsAnyIgnoreCase("A", (String[]) null));

        assertTrue(StringUtil.equalsAny("a", "b", "a"));
        assertFalse(StringUtil.equalsAny("a", "b"));
        assertFalse(StringUtil.equalsAny(NULL_STRING, "b"));
        assertFalse(StringUtil.equalsAny("a", (String[]) null));

        assertTrue(StringUtil.equalsAny((Object) "1", (Object) "2", (Object) Integer.valueOf(1)));
        assertFalse(StringUtil.equalsAny((Object) "1", (Object) "2"));
        assertFalse(StringUtil.equalsAny(NULL_OBJECT, (Object) "2"));
        assertFalse(StringUtil.equalsAny((Object) "1", (Object[]) null));

        assertTrue(StringUtil.equals((Object) Integer.valueOf(1), (Object) "1"));
        assertFalse(StringUtil.equals(NULL_OBJECT, (Object) "1"));
        assertFalse(StringUtil.equals((Object) "1", NULL_OBJECT));
        assertTrue(StringUtil.equals("a", "a"));
        assertFalse(StringUtil.equals(NULL_STRING, "a"));

        assertTrue(StringUtil.equalsIgnoreCase((Object) "A", (Object) "a"));
        assertFalse(StringUtil.equalsIgnoreCase(NULL_OBJECT, (Object) "a"));
        assertTrue(StringUtil.equalsIgnoreCase("A", "a"));
        assertFalse(StringUtil.equalsIgnoreCase("A", NULL_STRING));

        assertTrue(StringUtil.equals((Object) "5", 5));
        assertFalse(StringUtil.equals((Object) "5", 6));
        assertFalse(StringUtil.equals(NULL_OBJECT, 5));
        assertTrue(StringUtil.notEquals((Object) "5", 6));
        assertTrue(StringUtil.notEquals("a", "b"));
        assertFalse(StringUtil.notEquals("a", "a"));
        assertTrue(StringUtil.notEquals((Object) "a", (Object) "b"));
    }

    @Test
    void comparisons() {
        assertEquals(0, StringUtil.compareIgnoreCase(NULL_STRING, NULL_STRING));
        assertEquals(-1, StringUtil.compareIgnoreCase(NULL_STRING, "a"));
        assertEquals(1, StringUtil.compareIgnoreCase("a", NULL_STRING));
        assertEquals(0, StringUtil.compareIgnoreCase("A", "a"));

        assertTrue(StringUtil.compare((Object) "a", (Object) "b") < 0);
        assertEquals(0, StringUtil.compare(NULL_OBJECT, NULL_OBJECT));
        assertEquals(0, StringUtil.compare(NULL_STRING, NULL_STRING));
        assertEquals(-1, StringUtil.compare(NULL_STRING, "a"));
        assertEquals(1, StringUtil.compare("a", NULL_STRING));
        assertTrue(StringUtil.compare("b", "a") > 0);
    }

    @Test
    void wildCards() {
        assertTrue(StringUtil.wildCardMatch("hello", "h*o"));
        assertTrue(StringUtil.wildCardMatch("hello", "h?llo"));
        assertTrue(StringUtil.wildCardMatch("hello", "H*"));
        assertTrue(StringUtil.wildCardMatch("hello", "*"));
        assertTrue(StringUtil.wildCardMatch("abcabc", "*bc"));
        assertTrue(StringUtil.wildCardMatch("hello", "hello"));
        assertFalse(StringUtil.wildCardMatch("hello", "x*"));
        assertFalse(StringUtil.wildCardMatch("hello", "h?lo"));
        assertFalse(StringUtil.wildCardMatch("Hello", "h*", false));
        assertTrue(StringUtil.wildCardMatch("Hello", "H*", false));
        assertTrue(StringUtil.wildCardMatch(null, null));
        assertFalse(StringUtil.wildCardMatch(null, "a"));
        assertFalse(StringUtil.wildCardMatch("a", null));
    }
}
