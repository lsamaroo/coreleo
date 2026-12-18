package com.coreleo.datastructure.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimpleGridTest {

    private SimpleGrid<String, String, Integer> grid;

    @BeforeEach
    void build() {
        this.grid = new SimpleGrid<>();
        this.grid.addRow("r1");
        this.grid.addRow("r2");
        this.grid.addRow("r3");
        this.grid.addColumn("c1");
        this.grid.addColumn("c2");
    }

    @Test
    void addsRowsAndColumnsOnce() {
        assertFalse(this.grid.addRow("r1"));
        assertFalse(this.grid.addColumn("c1"));
        assertTrue(this.grid.addRow(0, "first"));
        assertFalse(this.grid.addRow(0, "first"));
        assertTrue(this.grid.addColumn(0, "firstColumn"));
        assertFalse(this.grid.addColumn(0, "firstColumn"));
        assertEquals("first", this.grid.getRowId(0));
        assertEquals("firstColumn", this.grid.getColumnId(0));
        assertEquals(4, this.grid.getRowCount());
        assertEquals(3, this.grid.getColumnCount());
        assertTrue(this.grid.containsRow("r2"));
        assertFalse(this.grid.containsRow("zzz"));
        assertTrue(this.grid.containsColumn("c2"));
        assertFalse(this.grid.containsColumn("zzz"));
        assertEquals(1, this.grid.getRowIndex("r1"));
        assertEquals(-1, this.grid.getRowIndex("zzz"));
        assertEquals(2, this.grid.getColumnIndex("c2"));
    }

    @Test
    void putsAndGetsByIndexAndId() {
        assertTrue(this.grid.put("r1", "c1", 11));
        assertTrue(this.grid.put(1, 1, 22));
        assertEquals(11, this.grid.get("r1", "c1"));
        assertEquals(11, this.grid.get(0, 0));
        assertEquals(22, this.grid.get("r2", "c2"));
        assertFalse(this.grid.put("nope", "c1", 1));
        assertFalse(this.grid.put("r1", "nope", 1));
        assertFalse(this.grid.put(9, 0, 1));
        assertFalse(this.grid.put(0, 9, 1));
        assertNull(this.grid.get(9, 0));
        assertNull(this.grid.get(0, 9));
        assertNull(this.grid.get("r3", "c2"));
        assertNull(this.grid.getRowId(9));
        assertNull(this.grid.getColumnId(-1));
        assertEquals(2, this.grid.getValuesCount());
        assertTrue(this.grid.containsValue(22));
        assertFalse(this.grid.containsValue(99));
        assertEquals(2, this.grid.values().size());
    }

    @Test
    void removesValues() {
        this.grid.put("r1", "c1", 11);
        this.grid.put("r2", "c1", 21);
        assertEquals(11, this.grid.remove("r1", "c1"));
        assertNull(this.grid.remove("r1", "c1"));
        assertNull(this.grid.remove("nope", "c1"));
        assertNull(this.grid.remove("r1", "nope"));
        assertEquals(21, this.grid.remove(1, 0));
        assertNull(this.grid.remove(9, 0));
        assertNull(this.grid.remove(0, 9));
        assertEquals(0, this.grid.getValuesCount());
    }

    @Test
    void removesRowsAndColumnsWithTheirValues() {
        this.grid.put("r1", "c1", 11);
        this.grid.put("r2", "c1", 21);
        this.grid.put("r2", "c2", 22);

        assertTrue(this.grid.removeRow("r2"));
        assertFalse(this.grid.removeRow("r2"));
        assertEquals(2, this.grid.getRowCount());
        assertEquals(1, this.grid.getValuesCount());

        assertTrue(this.grid.removeColumn(0));
        assertFalse(this.grid.removeColumn(5));
        assertEquals(0, this.grid.getValuesCount());
        assertFalse(this.grid.removeColumn("c1"));
        assertTrue(this.grid.removeColumn("c2"));
        assertEquals(0, this.grid.getColumnCount());

        assertTrue(this.grid.removeRow(0));
        assertFalse(this.grid.removeRow(7));
    }

    @Test
    void clears() {
        this.grid.put("r1", "c1", 11);
        assertSame(this.grid, this.grid.clearValues());
        assertEquals(0, this.grid.getValuesCount());
        assertEquals(3, this.grid.getRowCount());
        this.grid.put("r1", "c1", 11);
        assertSame(this.grid, this.grid.clear());
        assertEquals(0, this.grid.getRowCount());
        assertEquals(0, this.grid.getColumnCount());
        assertEquals(0, this.grid.getValuesCount());
    }

    @Test
    void checksEmptiness() {
        this.grid.put("r2", "c2", 22);
        assertTrue(this.grid.isRowEmpty(0));
        assertFalse(this.grid.isRowEmpty(1));
        assertFalse(this.grid.isRowEmpty("r2"));
        assertTrue(this.grid.isRowEmpty("r1"));
        assertTrue(this.grid.isRowEmpty(99));
        assertTrue(this.grid.isColumnEmpty(0));
        assertFalse(this.grid.isColumnEmpty(1));
        assertFalse(this.grid.isColumnEmpty("c2"));
        assertTrue(this.grid.isColumnEmpty("c1"));
        assertTrue(this.grid.isColumnEmpty(99));
    }

    @Test
    void listsRowAndColumnValues() {
        this.grid.put("r1", "c2", 12);
        this.grid.put("r3", "c2", 32);
        assertEquals(List.of(12), this.grid.getRowValues(0, false));
        assertEquals(2, this.grid.getRowValues("r1", true).size());
        assertNull(this.grid.getRowValues(0, true).get(0));
        assertTrue(this.grid.getRowValues(99, true).isEmpty());
        assertEquals(List.of(12, 32), this.grid.getColumnValues(1, false));
        assertEquals(3, this.grid.getColumnValues("c2", true).size());
        assertEquals(3, this.grid.getColumnValues("c1", true).size());
        assertTrue(this.grid.getColumnValues(99, true).isEmpty());
    }

    @Test
    void exposesReadOnlyIds() {
        assertEquals(List.of("r1", "r2", "r3"), this.grid.getRowIds());
        assertEquals(List.of("c1", "c2"), this.grid.getColumnIds());
        assertThrows(UnsupportedOperationException.class, () -> this.grid.getRowIds().add("x"));
        assertThrows(UnsupportedOperationException.class, () -> this.grid.getColumnIds().add("x"));
    }

    @Test
    void sortsRowsByColumns() {
        this.grid.put("r1", "c1", 30);
        this.grid.put("r2", "c1", 10);
        this.grid.put("r3", "c1", 20);
        this.grid.sort(0);
        assertEquals(List.of("r2", "r3", "r1"), this.grid.getRowIds());
        // values follow their rows
        assertEquals(10, this.grid.get(0, 0));
        assertEquals(30, this.grid.get(2, 0));
    }

    @Test
    void sortsByTwoColumnsAndCustomComparators() {
        this.grid.put("r1", "c1", 1);
        this.grid.put("r2", "c1", 1);
        this.grid.put("r3", "c1", 0);
        this.grid.put("r1", "c2", 5);
        this.grid.put("r2", "c2", 4);
        this.grid.put("r3", "c2", 9);
        this.grid.sort(new int[] { 0, 1 });
        assertEquals(List.of("r3", "r2", "r1"), this.grid.getRowIds());

        final Comparator<Integer> descending = Comparator.reverseOrder();
        this.grid.sort(1, descending);
        assertEquals(descending, this.grid.getComparator(1));
        assertEquals(List.of("r3", "r1", "r2"), this.grid.getRowIds());

        this.grid.sort(new int[] { 0, 1 }, descending);
        assertEquals(List.of("r1", "r2", "r3"), this.grid.getRowIds());

        // a column index outside the grid is ignored
        this.grid.sort(9);
        assertEquals(3, this.grid.getRowCount());
    }

    @Test
    void printsValues() {
        this.grid.put("r1", "c1", 1);
        final String text = this.grid.toString();
        assertTrue(text.startsWith("1 null \n"));
        assertEquals(3, text.split("\n").length);
    }

    @Test
    void comparatorLookup() {
        assertNull(this.grid.getComparator(0));
        final Comparator<Integer> c = Comparator.naturalOrder();
        this.grid.setComparator(0, c);
        assertSame(c, this.grid.getComparator(0));
    }
}
