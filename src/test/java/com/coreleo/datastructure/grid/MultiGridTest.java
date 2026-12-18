package com.coreleo.datastructure.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.coreleo.SimpleException;

@SuppressWarnings({ "rawtypes", "unchecked" })
class MultiGridTest {

    private MultiGrid grid;

    @BeforeEach
    void build() {
        this.grid = new MultiGrid();
        this.grid.addRow("r1");
        this.grid.addRow("r2");
        this.grid.addColumn("c1");
        this.grid.addColumn("c2");
    }

    @Test
    void putsAppendToTheListAtACell() {
        assertTrue(this.grid.put(0, 0, "a"));
        assertTrue(this.grid.put(0, 0, "b"));
        assertTrue(this.grid.put(1, 1, "c"));
        assertFalse(this.grid.put(9, 9, "x"));
        assertEquals(List.of("a", "b"), this.grid.get(0, 0));
        assertEquals(List.of("a", "b"), this.grid.get((Object) "r1", (Object) "c1"));
        assertNull(this.grid.get(0, 1));
        assertEquals("a", this.grid.getFirstValue(0, 0));
        assertEquals("a", this.grid.getFirstValue((Object) "r1", (Object) "c1"));
        assertNull(this.grid.getFirstValue(0, 1));
    }

    @Test
    void countsAndFindsAllValues() {
        this.grid.put(0, 0, "a");
        this.grid.put(0, 0, "b");
        this.grid.put(1, 1, "c");
        assertEquals(3, this.grid.getValuesCount());
        assertEquals(2, this.grid.getValuesCount(0, 0));
        assertEquals(2, this.grid.getValuesCount((Object) "r1", (Object) "c1"));
        assertEquals(0, this.grid.getValuesCount(0, 1));
        assertTrue(this.grid.containsValue("c"));
        assertFalse(this.grid.containsValue("z"));
        assertTrue(this.grid.containsValue(0, 0, "b"));
        assertFalse(this.grid.containsValue(0, 0, "c"));
        assertTrue(this.grid.containsValue((Object) "r2", (Object) "c2", "c"));
        assertFalse(this.grid.containsValue((Object) "r2", (Object) "c1", "c"));
        assertEquals(3, this.grid.values().size());
        assertTrue(this.grid.values().containsAll(List.of("a", "b", "c")));
    }

    @Test
    void removesAndClearsValuesInACell() {
        this.grid.put(0, 0, "a");
        this.grid.put(0, 0, "b");
        this.grid.put(0, 1, "x");
        this.grid.put(1, 0, "y");
        this.grid.put(1, 0, "z");
        assertTrue(this.grid.remove(0, 0, "a"));
        assertFalse(this.grid.remove(0, 0, "a"));
        assertTrue(this.grid.remove((Object) "r2", (Object) "c1", "z"));
        assertEquals(List.of("b"), this.grid.get(0, 0));
        assertSame(this.grid, this.grid.clearValues(0, 0));
        assertEquals(0, this.grid.getValuesCount(0, 0));
        assertSame(this.grid, this.grid.clearValues((Object) "r2", (Object) "c1"));
        assertEquals(0, this.grid.getValuesCount((Object) "r2", (Object) "c1"));
        assertEquals(1, this.grid.getValuesCount());
    }

    @Test
    void sortingIsNotSupported() {
        assertThrows(SimpleException.class, () -> this.grid.sort(0));
        assertThrows(SimpleException.class, () -> this.grid.sort(new int[] { 0 }));
    }
}
