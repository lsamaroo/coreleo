package com.coreleo.util.date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import org.junit.jupiter.api.Test;

class DateRangeTest {

    private static Date day(final int year, final int month, final int day) {
        return new GregorianCalendar(year, month - 1, day).getTime();
    }

    @Test
    void keepsStartAndEndApart() {
        final DateRange range = new DateRange(day(2024, 1, 1), day(2024, 1, 10));
        assertEquals(day(2024, 1, 1), range.getStartDate());
        assertEquals(day(2024, 1, 10), range.getEndDate());
        range.setStartDate(day(2024, 1, 2));
        range.setEndDate(day(2024, 1, 3));
        assertEquals(day(2024, 1, 2), range.getStartDate());
        assertEquals(day(2024, 1, 3), range.getEndDate());
        assertNotNull(new DateRange().toString());
    }

    @Test
    void parsesFromText() {
        final DateRange range = new DateRange("01-05-2024 to 01-09-2024");
        final Calendar start = Calendar.getInstance();
        start.setTime(range.getStartDate());
        assertEquals(2024, start.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, start.get(Calendar.MONTH));
        assertEquals(5, start.get(Calendar.DAY_OF_MONTH));
        assertEquals(4, range.getNumberOfDaysBetweenDates());
    }

    @Test
    void detectsBackwardsRanges() {
        assertFalse(new DateRange(day(2024, 1, 1), day(2024, 1, 2)).isStartDateAfterEndDate());
        assertTrue(new DateRange(day(2024, 1, 3), day(2024, 1, 2)).isStartDateAfterEndDate());
    }

    @Test
    void ordersByStartThenEnd() {
        final DateRange a = new DateRange(day(2024, 1, 1), day(2024, 1, 5));
        final DateRange b = new DateRange(day(2024, 1, 2), day(2024, 1, 3));
        final DateRange c = new DateRange(day(2024, 1, 1), day(2024, 1, 9));
        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertTrue(a.compareTo(c) < 0);
        assertEquals(0, a.compareTo(new DateRange(day(2024, 1, 1), day(2024, 1, 5))));
        assertEquals(-1, a.compareTo(null));
        assertEquals(a, new DateRange(day(2024, 1, 1), day(2024, 1, 5)));
        assertFalse(a.equals(b));
        assertEquals(a.hashCode(), new DateRange(day(2024, 1, 1), day(2024, 1, 5)).hashCode());
        assertTrue(a.toString().contains(" to "));
    }
}
