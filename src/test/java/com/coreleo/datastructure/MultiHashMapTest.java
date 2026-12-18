package com.coreleo.datastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "deprecation", "rawtypes", "unchecked" })
class MultiHashMapTest {

    @Test
    void putCollectsValuesPerKey() {
        final MultiHashMap map = new MultiHashMap();
        map.put("a", 1);
        map.put("a", 2);
        map.put("b", 3);
        assertEquals(List.of(1, 2), map.getCollection("a"));
        assertEquals(2, map.size("a"));
        assertEquals(0, map.size("missing"));
        assertEquals(3, map.totalSize());
        assertNull(map.getCollection("missing"));
    }

    @Test
    void searchesValues() {
        final MultiHashMap map = new MultiHashMap();
        map.put("a", 1);
        map.put("b", 2);
        assertTrue(map.containsValue("a", 1));
        assertFalse(map.containsValue("a", 2));
        assertFalse(map.containsValue("missing", 1));
        assertTrue(map.containsValue((Object) 2));
        assertFalse(map.containsValue((Object) 9));
        assertEquals(List.of(1, 2).size(), map.values().size());
        assertTrue(map.values().containsAll(List.of(1, 2)));
    }

    @Test
    void iteratesAndRemoves() {
        final MultiHashMap map = new MultiHashMap();
        map.put("a", 1);
        map.put("a", 2);
        final Iterator it = map.iterator("a");
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertFalse(map.iterator("missing").hasNext());
        assertTrue(map.remove("a", 1));
        assertFalse(map.remove("a", 1));
        assertFalse(map.remove("missing", 1));
        assertEquals(List.of(2), map.getCollection("a"));
    }

    @Test
    void putAllAddsToNewAndExistingKeys() {
        final MultiHashMap map = new MultiHashMap();
        assertFalse(map.putAll("a", null));
        assertTrue(map.putAll("a", List.of(1, 2)));
        assertEquals(List.of(1, 2), map.getCollection("a"));
        assertTrue(map.putAll("a", List.of(3)));
        assertEquals(List.of(1, 2, 3), map.getCollection("a"));
    }
}
