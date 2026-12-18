package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class MapUtilTest {

    private static Map<String, Object> mapOf(final Object... keysAndValues) {
        final Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return map;
    }

    @Test
    void sortsByKey() {
        final Map<String, Object> sorted = (Map<String, Object>) MapUtil.sort(mapOf("b", 1, "a", 2));
        assertEquals(List.of("a", "b"), List.copyOf(sorted.keySet()));
    }

    @Test
    void clearsAndTests() {
        final Map<String, Object> map = mapOf("a", 1);
        assertTrue(MapUtil.containsKey(map, "a"));
        assertFalse(MapUtil.containsKey(map, "b"));
        assertFalse(MapUtil.containsKey(null, "a"));
        assertTrue(MapUtil.containsValue(map, 1));
        assertFalse(MapUtil.containsValue(map, 2));
        assertFalse(MapUtil.containsValue(null, 1));
        assertTrue(MapUtil.isNotEmpty(map));
        assertTrue(MapUtil.isEmpty(null));
        assertTrue(MapUtil.isEmpty(new HashMap<>()));
        assertTrue(MapUtil.isEmpty("not a map"));
        MapUtil.clear(map);
        assertTrue(map.isEmpty());
        MapUtil.clear(null);
    }

    @Test
    void readsValuesAsObjectArrays() {
        final Map<String, Object> map = mapOf("s", "one", "sa", new String[] { "a", "b" }, "oa", new Object[] { 1, 2 },
                "c", List.of(1, 2), "n", 5);
        assertArrayEquals(new String[] { "one" }, MapUtil.getValueAsObjectArray(map, "s"));
        assertArrayEquals(new String[] { "a", "b" }, MapUtil.getValueAsObjectArray(map, "sa"));
        assertArrayEquals(new Object[] { 1, 2 }, MapUtil.getValueAsObjectArray(map, "oa"));
        assertArrayEquals(new Object[] { 1, 2 }, MapUtil.getValueAsObjectArray(map, "c"));
        assertArrayEquals(new Object[] { 5 }, MapUtil.getValueAsObjectArray(map, "n"));
        assertNull(MapUtil.getValueAsObjectArray(map, "missing"));
    }

    @Test
    void readsFirstValue() {
        final Map<String, Object> map = mapOf("oa", new Object[] { 1, 2 }, "list", List.of(3, 4), "set",
                new LinkedHashSet<>(List.of(5, 6)), "plain", 7, "empty", new Object[0]);
        assertEquals(1, MapUtil.getValue(map, "oa"));
        assertEquals(3, MapUtil.getValue(map, "list"));
        assertEquals(5, MapUtil.getValue(map, "set"));
        assertEquals(7, MapUtil.getValue(map, "plain"));
        assertNull(MapUtil.getValue(map, "empty"));
        assertNull(MapUtil.getValue(map, "missing"));
        assertNull(MapUtil.getValue(null, "oa"));
        assertNull(MapUtil.getValue(map, null));
    }

    @Test
    void readsTypedArrays() {
        final Map<String, Object> map = mapOf("s", new String[] { "1", "2" }, "i", new Integer[] { 3, 4 }, "bad",
                new String[] { "x" }, "l", List.of(5L));
        assertArrayEquals(new String[] { "1", "2" }, MapUtil.getStringArray(map, "s"));
        assertArrayEquals(new String[] { "3", "4" }, MapUtil.getStringArray(map, "i"));
        assertNull(MapUtil.getStringArray(map, "missing"));

        assertArrayEquals(new int[] { 1, 2 }, MapUtil.getIntegerArray(map, "s"));
        assertNull(MapUtil.getIntegerArray(map, "missing"));
        assertArrayEquals(new int[] { 9 }, MapUtil.getIntegerArray(map, "bad", new int[] { 9 }));
        assertArrayEquals(new int[] { 1, 2 }, MapUtil.getIntegerArray(map, "s", new int[] { 9 }));

        assertArrayEquals(new Integer[] { 1, 2 }, MapUtil.getIntegerObjectArray(map, "s"));
        assertArrayEquals(new Integer[] { 3, 4 }, MapUtil.getIntegerObjectArray(map, "i"));
        assertArrayEquals(new Integer[] { 5 }, MapUtil.getIntegerObjectArray(map, "l"));
        assertArrayEquals(new Integer[] { 9 }, MapUtil.getIntegerObjectArray(map, "bad", new Integer[] { 9 }));
        assertArrayEquals(new Integer[] { 1, 2 }, MapUtil.getIntegerObjectArray(map, "s", new Integer[] { 9 }));
    }

    @Test
    void parsesQueryStrings() {
        final Map<String, Object[]> map = MapUtil.queryStringtoMap("a=1&b=two%20words&a=3&a=4");
        assertArrayEquals(new Object[] { "1", "3", "4" }, map.get("a"));
        assertArrayEquals(new Object[] { "two words" }, map.get("b"));
        assertTrue(MapUtil.queryStringtoMap(null).isEmpty());
        assertTrue(MapUtil.queryStringtoMap("").isEmpty());
        assertArrayEquals(new Object[] { null }, MapUtil.queryStringtoMap("flag").get("flag"));
    }

    @Test
    void parsesDelimitedKeys() {
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), MapUtil.commaDelimitedStringToMapKeys("a,b").keySet());
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b")), MapUtil.delimitedStringToMapKeys("a|b", "|").keySet());
        assertTrue(MapUtil.delimitedStringToMapKeys(null, "|").isEmpty());
        assertTrue(MapUtil.delimitedStringToMapKeys("a", null).isEmpty());
    }
}
