package com.coreleo.datastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RangeTest {

    @Test
    void holdsStartAndEnd() {
        final Range<Integer> range = new Range<>();
        assertNull(range.getStart());
        range.setStart(1);
        range.setEnd(5);
        assertEquals(1, range.getStart());
        assertEquals(5, range.getEnd());
        assertEquals(1, new Range<>(1, 5).getStart());
    }

    @Test
    void containsIsInclusive() {
        final Range<Integer> range = new Range<>(1, 5);
        assertTrue(range.contains(1));
        assertTrue(range.contains(3));
        assertTrue(range.contains(5));
        assertFalse(range.contains(0));
        assertFalse(range.contains(6));
    }

    @Test
    void comparesByStartThenEnd() {
        assertTrue(new Range<>(1, 5).compareTo(new Range<>(2, 3)) < 0);
        assertTrue(new Range<>(2, 3).compareTo(new Range<>(1, 5)) > 0);
        assertTrue(new Range<>(1, 3).compareTo(new Range<>(1, 5)) < 0);
        assertEquals(0, new Range<>(1, 5).compareTo(new Range<>(1, 5)));
    }

    @Test
    void equalsAndHashCodeAgree() {
        assertEquals(new Range<>(1, 5), new Range<>(1, 5));
        assertFalse(new Range<>(1, 5).equals(new Range<>(1, 6)));
        assertEquals(new Range<>(1, 5).hashCode(), new Range<>(1, 5).hashCode());
    }
}
