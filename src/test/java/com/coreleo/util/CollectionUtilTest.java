package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.coreleo.util.closure.SurroundWithSingleQuote;

class CollectionUtilTest {

    private static List<Integer> list(final Integer... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    @Test
    void splitsIntoViewsOrCopies() {
        final List<Integer> source = list(1, 2, 3, 4, 5);
        final List<List<Integer>> views = CollectionUtil.split(source, 2);
        assertEquals(3, views.size());
        assertEquals(List.of(5), views.get(2));
        views.get(0).set(0, 99);
        assertEquals(99, source.get(0));

        final List<List<Integer>> copies = CollectionUtil.split(source, 2, false);
        copies.get(0).set(0, 1);
        assertEquals(99, source.get(0));
        assertTrue(CollectionUtil.split(list(), 2).isEmpty());
    }

    @Test
    void changesLists() {
        final List<Integer> values = list(1, 2);
        assertTrue(CollectionUtil.contains(values, 1));
        assertFalse(CollectionUtil.contains(values, 5));
        assertFalse(CollectionUtil.contains(null, 1));
        assertTrue(CollectionUtil.remove(values, Integer.valueOf(1)));
        assertFalse(CollectionUtil.remove(null, 1));
        CollectionUtil.clear(values);
        assertTrue(values.isEmpty());
        CollectionUtil.clear((List<Integer>) null);
    }

    @Test
    void visitsEachItem() {
        final StringBuilder seen = new StringBuilder();
        CollectionUtil.forEach(list(1, 2), x -> seen.append(x));
        CollectionUtil.forEach((Collection<Integer>) new LinkedHashSet<>(List.of(3, 4)), x -> seen.append(x));
        assertEquals("1234", seen.toString());
    }

    @Test
    void readsItems() {
        final List<String> values = List.of("a", "b");
        assertEquals("a", CollectionUtil.getFirst(values));
        assertEquals("b", CollectionUtil.get(values, 1));
        assertNull(CollectionUtil.get(values, 2));
        assertNull(CollectionUtil.get(values, -1));
        assertNull(CollectionUtil.get(List.<String>of(), 0));
        assertNull(CollectionUtil.getFirst((List<String>) null));

        final Collection<String> set = new LinkedHashSet<>(values);
        assertEquals("a", CollectionUtil.getFirst(set));
        assertEquals("b", CollectionUtil.get(set, 1));
        assertNull(CollectionUtil.get(set, 2));
        assertNull(CollectionUtil.get(set, -1));
        assertNull(CollectionUtil.get((Collection<String>) new LinkedHashSet<String>(), 0));
    }

    @Test
    void sizeBoundsAndEmptiness() {
        assertEquals(0, CollectionUtil.size(null));
        assertEquals(2, CollectionUtil.size(List.of(1, 2)));
        assertTrue(CollectionUtil.isInbounds(List.of(1, 2), 1));
        assertFalse(CollectionUtil.isInbounds(List.of(1, 2), 2));
        assertFalse(CollectionUtil.isInbounds(null, 0));
        assertTrue(CollectionUtil.isInbounds(List.of(1, 2), (Object) "0"));
        assertFalse(CollectionUtil.isInbounds(List.of(1, 2), (Object) "x"));
        assertFalse(CollectionUtil.isInbounds(null, (Object) "0"));

        assertTrue(CollectionUtil.isEmpty(null));
        assertTrue(CollectionUtil.isEmpty(List.of()));
        assertTrue(CollectionUtil.isEmpty("not a collection"));
        assertTrue(CollectionUtil.isNotEmpty(List.of(1)));
    }

    @Test
    void delimitedStrings() {
        assertEquals(List.of("a", "b"), CollectionUtil.commaDelimitedStringToList("a, b"));
        assertEquals(List.of("a", "b"), CollectionUtil.delimitedStringToList("a|b", "|"));
        assertEquals(List.of("a,b"), CollectionUtil.delimitedStringToList("a,b", null));
        assertNull(CollectionUtil.delimitedStringToList(null, ","));
        assertEquals("1,2", CollectionUtil.toCommaDelimitedString((Collection<?>) new LinkedHashSet<>(List.of(1, 2))));
        assertEquals("1|2", CollectionUtil.toDelimitedString((Collection<?>) new LinkedHashSet<>(List.of(1, 2)), "|"));
        assertEquals("1,2", CollectionUtil.toCommaDelimitedString(List.of(1, 2)));
        assertEquals("1|2", CollectionUtil.toDelimitedString(List.of(1, 2), "|"));
        assertEquals("'1'|'2'", CollectionUtil.toDelimitedString(List.of(1, 2), "|", new SurroundWithSingleQuote()));
        assertEquals(List.of(1, 2), CollectionUtil.delimitedStringToIntegerObjectList("1;2", ";"));
        assertEquals(List.of(1, 2), CollectionUtil.commaDelimitedStringToIntegerObjectList("1,2"));
        assertNull(CollectionUtil.delimitedStringToIntegerObjectList(null, ","));
        assertThrows(NumberFormatException.class, () -> CollectionUtil.commaDelimitedStringToIntegerObjectList("a"));
    }

    @Test
    void comparesAsSets() {
        assertTrue(CollectionUtil.compare(List.of(1, 2, 3), List.of(3, 2, 1)));
        assertFalse(CollectionUtil.compare(List.of(1, 2, 3), List.of(1, 2, 4)));
        assertFalse(CollectionUtil.compare(List.of(1, 2), List.of(1, 2, 3)));
        assertTrue(CollectionUtil.compare((List<Integer>) null, List.<Integer>of()));
        assertTrue(CollectionUtil.compare(List.<Integer>of(), null));
    }

    @Test
    void convertsToStringArraysAndLists() {
        assertArrayEquals(new String[] { "1", "null" }, CollectionUtil.toStringArray((Collection<?>) new LinkedHashSet<>(
                Arrays.asList(1, null))));
        assertArrayEquals(new String[] { "1", "null" }, CollectionUtil.toStringArray(Arrays.asList(1, null)));

        final List<Integer> alreadyList = list(1);
        assertSame(alreadyList, CollectionUtil.toList(alreadyList));
        assertEquals(List.of(1, 2), CollectionUtil.toList((Collection<Integer>) new LinkedHashSet<>(List.of(1, 2))));
        assertNull(CollectionUtil.toList((Collection<Integer>) null));
        assertEquals(List.of("a", "b"), CollectionUtil.toList("a", "b"));
        assertNull(CollectionUtil.toList((Object[]) null));
        assertEquals(List.of(1, 2), CollectionUtil.toIntegerObjectList("1", 2L));
        assertNull(CollectionUtil.toIntegerObjectList((Object[]) null));
    }

    @Test
    void merges() {
        assertEquals(List.of(1, 2, 3), CollectionUtil.merge(List.of(1, 2), List.of(3)));
        assertEquals(List.of(1), CollectionUtil.merge(List.of(1), null));
        assertEquals(List.of(2), CollectionUtil.merge(null, List.of(2)));
        assertNull(CollectionUtil.merge(null, null));
    }

    @Test
    void sorts() {
        final List<Integer> unsorted = list(3, 1, 2);
        assertSame(unsorted, CollectionUtil.sort(unsorted));
        assertEquals(List.of(1, 2, 3), unsorted);
        final Set<Integer> set = new LinkedHashSet<>(List.of(3, 1, 2));
        assertEquals(List.of(1, 2, 3), CollectionUtil.sort(set));
        assertNull(CollectionUtil.sort((Collection<Integer>) null));

        final Comparator<Integer> reverse = Comparator.reverseOrder();
        final Collection<Integer> asCollection = list(1, 3, 2);
        assertSame(asCollection, CollectionUtil.sort(asCollection, reverse));
        assertEquals(List.of(3, 2, 1), asCollection);
        assertEquals(List.of(3, 2, 1), CollectionUtil.sort(set, reverse));
        assertSame(set, CollectionUtil.sort(set, null));
        assertNull(CollectionUtil.sort((Collection<Integer>) null, reverse));

        final List<Integer> asList = list(1, 3, 2);
        assertEquals(List.of(3, 2, 1), CollectionUtil.sort(asList, reverse));
        assertSame(asList, CollectionUtil.sort(asList, null));
        assertNull(CollectionUtil.sort((List<Integer>) null, reverse));
    }

    @Test
    void canBeSubclassed() {
        assertTrue(new CollectionUtils() instanceof CollectionUtil);
    }
}
