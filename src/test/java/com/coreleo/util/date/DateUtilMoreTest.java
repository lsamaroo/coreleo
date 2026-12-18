package com.coreleo.util.date;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.coreleo.SimpleException;

/** Covers DateUtil methods that DateUtilTest does not reach. Dates are fixed so results do not depend on today. */
@SuppressWarnings("deprecation")
class DateUtilMoreTest {

    private static Locale savedLocale;

    @BeforeAll
    static void useUsLocale() {
        savedLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void restoreLocale() {
        Locale.setDefault(savedLocale);
    }

    private static Calendar cal(final int year, final int month, final int day) {
        final Calendar c = new GregorianCalendar(year, month, day);
        c.getTimeInMillis(); // computes the fields, as a calendar read from a Date has
        return c;
    }

    private static Date date(final int year, final int month, final int day) {
        return cal(year, month, day).getTime();
    }

    private static String ymd(final Date d) {
        return DateUtil.yyyyMMddHyphened.format(d);
    }

    private static String ymd(final Calendar c) {
        return DateUtil.yyyyMMddHyphened.format(c);
    }

    private static String[] ymd(final Date[] dates) {
        final String[] out = new String[dates.length];
        for (int i = 0; i < dates.length; i++) {
            out[i] = ymd(dates[i]);
        }
        return out;
    }

    @Test
    void beforeAndAfter() {
        final Date early = date(2024, 0, 1);
        final Date late = date(2024, 0, 2);
        assertTrue(DateUtil.before(early, late));
        assertFalse(DateUtil.before(late, early));
        assertFalse(DateUtil.before((Date) null, late));
        assertTrue(DateUtil.before(early, cal(2024, 0, 2)));
        assertFalse(DateUtil.before(early, (Calendar) null));
        assertTrue(DateUtil.before(cal(2024, 0, 1), cal(2024, 0, 2)));
        assertFalse(DateUtil.before((Calendar) null, cal(2024, 0, 2)));

        assertTrue(DateUtil.after(late, early));
        assertFalse(DateUtil.after(early, late));
        assertFalse(DateUtil.after(late, (Date) null));
        assertTrue(DateUtil.after(late, cal(2024, 0, 1)));
        assertFalse(DateUtil.after((Date) null, cal(2024, 0, 1)));
        assertTrue(DateUtil.after(cal(2024, 0, 2), cal(2024, 0, 1)));
        assertFalse(DateUtil.after(cal(2024, 0, 2), (Calendar) null));
    }

    @Test
    void comparing() {
        final Date early = date(2024, 0, 1);
        final Date late = date(2024, 0, 2);
        assertEquals(0, DateUtil.compare((Date) null, (Date) null));
        assertEquals(-1, DateUtil.compare((Date) null, late));
        assertEquals(1, DateUtil.compare(late, (Date) null));
        assertTrue(DateUtil.compare(early, late) < 0);

        assertEquals(0, DateUtil.compare((Object) null, (Object) null));
        assertEquals(-1, DateUtil.compare((Object) null, (Object) late));
        assertEquals(1, DateUtil.compare((Object) late, (Object) null));
        assertTrue(DateUtil.compare((Object) early, (Object) cal(2024, 0, 2)) < 0);
        assertEquals(0, DateUtil.compare((Object) early, (Object) cal(2024, 0, 1)));
    }

    @Test
    void timeZonesAndTimestamps() {
        final Date date = new Date(1704067200000L);
        final Calendar utc = DateUtil.utcTo(date, TimeZone.getTimeZone("America/New_York"));
        assertEquals(date.getTime(), utc.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("America/New_York"), utc.getTimeZone());
        assertEquals(1704067200L, DateUtil.getUnixTimestamp(date));

        assertEquals(date.getTime(), DateUtil.toTimestamp(date).getTime());
        final Timestamp fromCalendar = DateUtil.toTimestamp(cal(2024, 0, 1));
        assertEquals(cal(2024, 0, 1).getTimeInMillis(), fromCalendar.getTime());
        assertThrows(IllegalArgumentException.class, () -> DateUtil.toTimestamp((Date) null));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.toTimestamp((Calendar) null));
    }

    @Test
    void isoCalendars() {
        final Calendar original = cal(2024, 0, 1);
        final Calendar iso = DateUtil.toISO(original);
        assertNotSame(original, iso);
        assertEquals(Calendar.MONDAY, iso.getFirstDayOfWeek());
        assertEquals(4, iso.getMinimalDaysInFirstWeek());
        final Calendar isoFromDate = DateUtil.toISO(date(2024, 0, 1));
        assertEquals(Calendar.MONDAY, isoFromDate.getFirstDayOfWeek());
        assertEquals(4, isoFromDate.getMinimalDaysInFirstWeek());
        assertEquals(1, DateUtil.getISOWeekOfYear(cal(2024, 0, 1)));
        assertEquals(52, DateUtil.getISOWeekOfYear(date(2023, 11, 31)));
        assertEquals(DateUtil.getWeekOfYear(cal(2024, 5, 15)), DateUtil.getWeekOfYear(date(2024, 5, 15)));
    }

    @Test
    void formattingAndParsing() {
        assertEquals("2024-03-05", DateUtil.format(cal(2024, 2, 5), "yyyy-MM-dd"));
        assertEquals(date(2024, 2, 5), DateUtil.parse("2024-03-05", "yyyy-MM-dd"));
        assertEquals(date(2024, 2, 5), DateUtil.parse("2024-03-05", "yyyy-MM-dd", true));
        assertThrows(SimpleException.class, () -> DateUtil.parse("nope", "yyyy-MM-dd"));
        assertThrows(SimpleException.class, () -> DateUtil.parse("2024-02-30", "yyyy-MM-dd", false));
        assertThrows(SimpleException.class, () -> DateUtil.parse("nope", "yyyy-MM-dd", true));
        assertEquals(1704067200000L,
                DateUtil.parse("2024-01-01 00:00", "yyyy-MM-dd HH:mm", TimeZone.getTimeZone("UTC")).getTime());
        assertThrows(SimpleException.class,
                () -> DateUtil.parse("nope", "yyyy-MM-dd HH:mm", TimeZone.getTimeZone("UTC")));
        assertEquals(date(2024, 2, 5), DateUtil.parse(new SimpleDateFormat("yyyy-MM-dd"), "2024-03-05"));
        assertNull(DateUtil.parse(new SimpleDateFormat("yyyy-MM-dd"), "nope"));
    }

    @Test
    void validatesDates() {
        assertTrue(DateUtil.isValidDate("2024-02-29", "yyyy-MM-dd"));
        assertFalse(DateUtil.isValidDate("2024-02-30", "yyyy-MM-dd"));
        assertFalse(DateUtil.isValidDate("nope", "yyyy-MM-dd"));
        assertTrue(DateUtil.isValidDate(1, 29, 2024));
        assertFalse(DateUtil.isValidDate(1, 30, 2024));
        assertFalse(DateUtil.isValidDate(1, 29, 2023));
        assertTrue(DateUtil.isValidDate("1", "29", "2024"));
        assertFalse(DateUtil.isValidDate("x", "1", "2024"));
        assertFalse(DateUtil.isValidDate("1", "30", "2024"));
    }

    @Test
    void toCalendarFromObjectsAndDates() {
        final Date d = date(2024, 5, 15);
        final Calendar c = cal(2024, 5, 15);
        assertEquals(d, DateUtil.toCalendar((Object) d).getTime());
        assertSame(c, DateUtil.toCalendar((Object) c));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.toCalendar((Object) null));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.toCalendar((Object) "2024"));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.toCalendar((Date) null));

        final Calendar withTime = DateUtil.toCalendar(d, 13, 14, 15, 16);
        assertEquals(13, withTime.get(Calendar.HOUR_OF_DAY));
        assertEquals(14, withTime.get(Calendar.MINUTE));
        assertEquals(15, withTime.get(Calendar.SECOND));
        assertEquals(16, withTime.get(Calendar.MILLISECOND));
        final Calendar withStrings = DateUtil.toCalendar(d, "7", "8", "9");
        assertEquals(7, withStrings.get(Calendar.HOUR_OF_DAY));
        assertEquals(8, withStrings.get(Calendar.MINUTE));
        assertEquals(9, withStrings.get(Calendar.SECOND));
    }

    @Test
    void toCalendarFromParts() {
        Calendar c = DateUtil.toCalendar(5, 15);
        assertEquals(5, c.get(Calendar.MONTH));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));
        c = DateUtil.toCalendar("5", "15");
        assertEquals(5, c.get(Calendar.MONTH));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));
        c = DateUtil.toCalendar(2024, 1, 29);
        assertEquals("2024-02-29", ymd(c));
        c = DateUtil.toCalendar("2024", "1", "29");
        assertEquals("2024-02-29", ymd(c));
        c = DateUtil.toCalendar(2024, 1, 29, 10, 11, 12);
        assertEquals("2024-02-29", ymd(c));
        assertEquals(10, c.get(Calendar.HOUR_OF_DAY));
        assertEquals(11, c.get(Calendar.MINUTE));
        assertEquals(12, c.get(Calendar.SECOND));
        c = DateUtil.toCalendar("2024", "1", "29", "10", "11", "12");
        assertEquals(12, c.get(Calendar.SECOND));
        c = DateUtil.toCalendar(2024, 1, 29, 10, 11, 12, 13);
        assertEquals(13, c.get(Calendar.MILLISECOND));
        c = DateUtil.toCalendar("2024", "1", "29", "10", "11", "12", "13");
        assertEquals(13, c.get(Calendar.MILLISECOND));
        assertThrows(NumberFormatException.class, () -> DateUtil.toCalendar("x", "1", "29"));
    }

    @Test
    void toDateFromParts() {
        assertEquals(5, DateUtil.getMonth(DateUtil.toDate(5, 15)));
        assertEquals(15, DateUtil.getDay(DateUtil.toDate(5, 15)));
        assertEquals(5, DateUtil.getMonth(DateUtil.toDate("5", "15")));
        assertEquals("2024-02-29", ymd(DateUtil.toDate(2024, 1, 29)));
        assertEquals("2024-02-29", ymd(DateUtil.toDate("2024", "1", "29")));
        assertEquals(12, DateUtil.getSecond(DateUtil.toDate(2024, 1, 29, 10, 11, 12)));
        assertEquals(12, DateUtil.getSecond(DateUtil.toDate("2024", "1", "29", "10", "11", "12")));
        assertEquals(13, DateUtil.toCalendar(2024, 1, 29, 10, 11, 12, 13).get(Calendar.MILLISECOND));
        assertEquals(13, DateUtil.toCalendar(DateUtil.toDate(2024, 1, 29, 10, 11, 12, 13), 10, 11, 12, 13)
                .get(Calendar.MILLISECOND));
        assertEquals(13, DateUtil.toCalendar(DateUtil.toDate("2024", "1", "29", "10", "11", "12", "13"), 10, 11, 12,
                13).get(Calendar.MILLISECOND));
        final Calendar c = cal(2024, 5, 15);
        assertEquals(c.getTimeInMillis(), DateUtil.toDate(c).getTime());
    }

    @Test
    void fieldAccessors() {
        final Calendar c = new GregorianCalendar(2024, 0, 1, 13, 14, 15);
        final Date d = c.getTime();
        assertEquals(Calendar.MONDAY, DateUtil.getDayOfWeek(c));
        assertEquals(Calendar.MONDAY, DateUtil.getDayOfWeek(d));
        assertEquals("mon", DateUtil.getDayOfWeekShortName(c));
        assertEquals("mon", DateUtil.getDayOfWeekShortName(d));
        assertEquals(1, DateUtil.getDay(c));
        assertEquals(1, DateUtil.getDay(d));
        assertEquals(2024, DateUtil.getYear(c));
        assertEquals(2024, DateUtil.getYear(d));
        assertEquals(0, DateUtil.getMonth(c));
        assertEquals(0, DateUtil.getMonth(d));
        assertEquals(13, DateUtil.getHourOfDay(c));
        assertEquals(13, DateUtil.getHourOfDay(d));
        assertEquals(14, DateUtil.getMinute(c));
        assertEquals(14, DateUtil.getMinute(d));
        assertEquals(15, DateUtil.getSecond(c));
        assertEquals(15, DateUtil.getSecond(d));
    }

    @Test
    void settingFields() {
        final Calendar c = new GregorianCalendar(2024, 0, 1, 13, 14, 15);
        final Calendar changed = DateUtil.setTime(c, 1, 2, 3, 4);
        assertEquals(1, changed.get(Calendar.HOUR_OF_DAY));
        assertEquals(4, changed.get(Calendar.MILLISECOND));
        assertEquals(13, c.get(Calendar.HOUR_OF_DAY));
        final Date changedDate = DateUtil.setTime(c.getTime(), 1, 2, 3, 4);
        assertEquals(2, DateUtil.getMinute(changedDate));
        assertNull(DateUtil.setTime((Date) null, 1, 2, 3, 4));
        assertEquals(0, DateUtil.getHourOfDay(DateUtil.zeroOutTime(c.getTime())));
        assertEquals(0, DateUtil.zeroOutTime(c).get(Calendar.MINUTE));

        assertEquals(6, DateUtil.getMonth(DateUtil.set(c.getTime(), Calendar.MONTH, 6)));
        assertEquals(6, DateUtil.set(c, Calendar.MONTH, 6).get(Calendar.MONTH));
        assertEquals(0, c.get(Calendar.MONTH));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.set((Calendar) null, Calendar.MONTH, 6));

        assertEquals(29, DateUtil.getActualMaximum(date(2024, 1, 10), Calendar.DAY_OF_MONTH));
        assertEquals(1, DateUtil.getActualMinimum(date(2024, 1, 10), Calendar.DAY_OF_MONTH));
        assertEquals("2024-02-29", ymd(DateUtil.setToLastDayOfMonth(date(2024, 1, 10))));
        assertEquals("2024-02-29", ymd(DateUtil.setToLastDayOfMonth(cal(2024, 1, 10))));
        assertEquals("2024-01-01", ymd(DateUtil.changeDayOfWeek(date(2024, 0, 3), Calendar.MONDAY)));
        assertEquals("2024-01-01", ymd(DateUtil.changeDayOfWeek(cal(2024, 0, 3), Calendar.MONDAY)));
        assertNotSame(c, DateUtil.clone(c));
    }

    @Test
    void relativeDays() {
        final Calendar today = DateUtil.today();
        assertEquals(1, DateUtil.getNumberOfDaysBetween(DateUtil.yesterday(), today, false));
        assertEquals(1, DateUtil.getNumberOfDaysBetween(today, DateUtil.tomorrow(), false));
    }

    @Test
    void daysBetween() {
        final Date start = date(2024, 0, 1);
        final Date end = date(2024, 0, 11);
        assertEquals(10, DateUtil.getNumberOfDaysBetween(start, end, false));
        assertEquals(10, DateUtil.getNumberOfDaysBetween(cal(2024, 0, 1), cal(2024, 0, 11), false));
        assertEquals(10, DateUtil.getNumberOfDaysBetween(cal(2024, 0, 1), cal(2024, 0, 11), true));

        assertEquals(11, DateUtil.getDaysBetween(start, end, true).length);
        assertEquals(9, DateUtil.getDaysBetween(start, end, false).length);
        assertEquals("2024-01-02", ymd(DateUtil.getDaysBetween(start, end, false)[0]));
        assertEquals(11, DateUtil.getDailyDatesBetween(start, end, true).length);
        assertNull(DateUtil.getDaysBetween(end, start, true));
        assertEquals(0, DateUtil.getDaysBetween(start, start, false).length);

        assertEquals(11, DateUtil.getDaysBetween(cal(2024, 0, 1), cal(2024, 0, 11), true).length);
        assertEquals(9, DateUtil.getDaysBetween(cal(2024, 0, 1), cal(2024, 0, 11), false).length);
        assertNull(DateUtil.getDaysBetween(cal(2024, 0, 11), cal(2024, 0, 1), true));

        assertArrayEquals(new String[] { "2024-01-01", "2024-01-02", "2024-01-03" },
                DateUtil.getFormattedDaysBetween(date(2024, 0, 1), date(2024, 0, 3), true, DateUtil.yyyyMMddHyphened));
        assertArrayEquals(new String[] { "2024-01-02" },
                DateUtil.getFormattedDaysBetween(date(2024, 0, 1), date(2024, 0, 3), false, DateUtil.yyyyMMddHyphened));
        assertArrayEquals(new String[] { "2024-01-01", "2024-01-02", "2024-01-03" },
                DateUtil.getFormattedDaysBetween(cal(2024, 0, 1), cal(2024, 0, 3), true, DateUtil.yyyyMMddHyphened));
        assertArrayEquals(new String[] { "2024-01-02" },
                DateUtil.getFormattedDaysBetween(cal(2024, 0, 1), cal(2024, 0, 3), false, DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedDaysBetween(date(2024, 0, 3), date(2024, 0, 1), true, DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedDaysBetween(cal(2024, 0, 3), cal(2024, 0, 1), true, DateUtil.yyyyMMddHyphened));
    }

    @Test
    void weeksBetween() {
        final Date start = date(2024, 0, 1);
        final Date end = date(2024, 0, 29);
        assertEquals(4, DateUtil.getNumberOfWeeksBetween(start, end));
        assertEquals(4, DateUtil.getNumberOfWeeksBetween(cal(2024, 0, 1), cal(2024, 0, 29)));

        assertEquals(5, DateUtil.getWeeksBetween(start, end, true).length);
        assertEquals(3, DateUtil.getWeeksBetween(start, end, false).length);
        assertEquals("2024-01-08", ymd(DateUtil.getWeeksBetween(start, end, false)[0]));
        assertNull(DateUtil.getWeeksBetween(end, start, true));
        assertEquals(5, DateUtil.getWeeksBetween(cal(2024, 0, 1), cal(2024, 0, 29), true).length);
        assertEquals(3, DateUtil.getWeeksBetween(cal(2024, 0, 1), cal(2024, 0, 29), false).length);
        assertNull(DateUtil.getWeeksBetween(cal(2024, 0, 29), cal(2024, 0, 1), true));
        assertEquals(0, DateUtil.getWeeksBetween(start, start, false).length);

        assertEquals(3, DateUtil.getFormattedWeeksBetween(date(2024, 0, 1), date(2024, 0, 15), true,
                DateUtil.yyyyMMddHyphened).length);
        assertArrayEquals(new String[] { "2024-01-08" }, DateUtil.getFormattedWeeksBetween(date(2024, 0, 1),
                date(2024, 0, 15), false, DateUtil.yyyyMMddHyphened));
        assertEquals(3, DateUtil.getFormattedWeeksBetween(cal(2024, 0, 1), cal(2024, 0, 15), true,
                DateUtil.yyyyMMddHyphened).length);
        assertArrayEquals(new String[] { "2024-01-08" }, DateUtil.getFormattedWeeksBetween(cal(2024, 0, 1),
                cal(2024, 0, 15), false, DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedWeeksBetween(date(2024, 0, 15), date(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedWeeksBetween(cal(2024, 0, 15), cal(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
    }

    @Test
    void monthsBetween() {
        final Date start = date(2024, 0, 1);
        final Date end = date(2024, 3, 1);
        assertEquals(3, DateUtil.getNumberOfMonthsBetween(start, end));
        assertEquals(3, DateUtil.getNumberOfMonthsBetween(cal(2024, 0, 1), cal(2024, 3, 1)));
        assertEquals(4, DateUtil.getMonthsBetween(start, end, true).length);
        assertArrayEquals(new String[] { "2024-02-01", "2024-03-01" }, ymd(DateUtil.getMonthsBetween(start, end, false)));
        assertNull(DateUtil.getMonthsBetween(end, start, true));
        assertEquals(4, DateUtil.getMonthsBetween(cal(2024, 0, 1), cal(2024, 3, 1), true).length);
        assertEquals(2, DateUtil.getMonthsBetween(cal(2024, 0, 1), cal(2024, 3, 1), false).length);
        assertNull(DateUtil.getMonthsBetween(cal(2024, 3, 1), cal(2024, 0, 1), true));

        assertArrayEquals(new String[] { "2024-01-01", "2024-02-01" },
                DateUtil.getFormattedMonthsBetween(date(2024, 0, 1), date(2024, 1, 1), true, DateUtil.yyyyMMddHyphened));
        assertEquals(0, DateUtil.getFormattedMonthsBetween(date(2024, 0, 1), date(2024, 1, 1), false,
                DateUtil.yyyyMMddHyphened).length);
        assertArrayEquals(new String[] { "2024-01-01", "2024-02-01" },
                DateUtil.getFormattedMonthsBetween(cal(2024, 0, 1), cal(2024, 1, 1), true, DateUtil.yyyyMMddHyphened));
        assertEquals(0, DateUtil.getFormattedMonthsBetween(cal(2024, 0, 1), cal(2024, 1, 1), false,
                DateUtil.yyyyMMddHyphened).length);
        assertNull(DateUtil.getFormattedMonthsBetween(date(2024, 1, 1), date(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedMonthsBetween(cal(2024, 1, 1), cal(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
    }

    @Test
    void yearsBetween() {
        final Date start = date(2024, 0, 1);
        final Date end = date(2027, 0, 1);
        assertEquals(3, DateUtil.getNumberOfYearsBetween(start, end));
        assertEquals(3, DateUtil.getNumberOfYearsBetween(cal(2024, 0, 1), cal(2027, 0, 1)));
        assertEquals(4, DateUtil.getYearsBetween(start, end, true).length);
        assertArrayEquals(new String[] { "2025-01-01", "2026-01-01" }, ymd(DateUtil.getYearsBetween(start, end, false)));
        assertNull(DateUtil.getYearsBetween(end, start, true));
        assertEquals(4, DateUtil.getYearsBetween(cal(2024, 0, 1), cal(2027, 0, 1), true).length);
        assertEquals(2, DateUtil.getYearsBetween(cal(2024, 0, 1), cal(2027, 0, 1), false).length);
        assertNull(DateUtil.getYearsBetween(cal(2027, 0, 1), cal(2024, 0, 1), true));

        assertArrayEquals(new String[] { "2024-01-01", "2025-01-01" },
                DateUtil.getFormattedYearsBetween(date(2024, 0, 1), date(2025, 0, 1), true, DateUtil.yyyyMMddHyphened));
        assertEquals(0, DateUtil.getFormattedYearsBetween(date(2024, 0, 1), date(2025, 0, 1), false,
                DateUtil.yyyyMMddHyphened).length);
        assertArrayEquals(new String[] { "2024-01-01", "2025-01-01" },
                DateUtil.getFormattedYearsBetween(cal(2024, 0, 1), cal(2025, 0, 1), true, DateUtil.yyyyMMddHyphened));
        assertEquals(0, DateUtil.getFormattedYearsBetween(cal(2024, 0, 1), cal(2025, 0, 1), false,
                DateUtil.yyyyMMddHyphened).length);
        assertNull(DateUtil.getFormattedYearsBetween(date(2025, 0, 1), date(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
        assertNull(DateUtil.getFormattedYearsBetween(cal(2025, 0, 1), cal(2024, 0, 1), true,
                DateUtil.yyyyMMddHyphened));
    }

    @Test
    void quarters() {
        final Date fiscalStart = date(2024, 0, 1);
        assertEquals(1, DateUtil.getQuarter(date(2024, 0, 1), fiscalStart));
        assertEquals(2, DateUtil.getQuarter(date(2024, 4, 15), fiscalStart));
        assertEquals(4, DateUtil.getQuarter(date(2024, 11, 31), fiscalStart));
        assertEquals(5, DateUtil.getQuarter(date(2025, 1, 1), fiscalStart));
        assertEquals(3, DateUtil.getQuarter(cal(2024, 7, 1), cal(2024, 0, 1)));

        assertArrayEquals(new String[] { "2024-01-01", "2024-04-01", "2024-07-01", "2024-10-01" },
                ymd(DateUtil.getQuarterStartDates(fiscalStart)));
        assertEquals("2024-10-01", ymd(DateUtil.getQuarterStartDates(cal(2024, 0, 1))[3]));
        assertArrayEquals(new String[] { "2024-03-31", "2024-06-30", "2024-09-30", "2024-12-31" },
                ymd(DateUtil.getQuarterEndDates(fiscalStart)));
        assertEquals("2024-12-31", ymd(DateUtil.getQuarterEndDates(cal(2024, 0, 1))[3]));
    }

    @Test
    void timeZoneOffsets() {
        final Date summer = date(2024, 6, 1);
        final TimeZone newYork = TimeZone.getTimeZone("America/New_York");
        final TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals(-4 * 3600 * 1000, DateUtil.getOffset(summer, "America/New_York"));
        assertEquals(-4, DateUtil.getOffsetInHoursBetweenTimeZones(summer, newYork, utc));
        assertEquals(-4, DateUtil.getOffsetInHoursBetweenTimeZones(summer, "America/New_York", "UTC"));
        assertEquals(-4, DateUtil.getOffsetInHoursBetweenTimeZones(summer, newYork, summer, utc));
        assertEquals(-4, DateUtil.getOffsetInHoursBetweenTimeZones(summer, "America/New_York", summer, "UTC"));
        // New York and Chicago share daylight saving rules, so the gap is always one hour
        final TimeZone chicago = TimeZone.getTimeZone("America/Chicago");
        assertEquals(1, DateUtil.getOffsetInHoursBetweenTimeZones("America/New_York", "America/Chicago"));
        assertEquals(1, DateUtil.getOffsetInHoursBetweenTimeZones(newYork, "America/Chicago"));
        assertEquals(1, DateUtil.getOffsetInHoursBetweenTimeZones("America/New_York", chicago));
        assertEquals(1, DateUtil.getOffsetInHoursBetweenTimeZones(newYork, chicago));
    }

    @Test
    void addingTime() {
        final Date base = new GregorianCalendar(2024, 0, 31, 10, 0, 0).getTime();
        assertEquals(5, DateUtil.getSecond(DateUtil.addSeconds(base, 5)));
        assertEquals(5, DateUtil.getMinute(DateUtil.addMinutes(base, 5)));
        assertEquals(15, DateUtil.getHourOfDay(DateUtil.addHours(base, 5)));
        assertEquals("2024-02-05", ymd(DateUtil.addDays(base, 5)));
        assertEquals("2024-02-07", ymd(DateUtil.addWeeks(base, 1)));
        assertEquals("2024-02-29", ymd(DateUtil.addMonths(base, 1)));
        assertEquals("2025-01-31", ymd(DateUtil.addYears(base, 1)));
        assertEquals("2024-01-30", ymd(DateUtil.addDays(base, -1)));

        final Calendar c = new GregorianCalendar(2024, 0, 31, 10, 0, 0);
        assertEquals(5, DateUtil.addSeconds(c, 5).get(Calendar.SECOND));
        assertEquals(5, DateUtil.addMinutes(c, 5).get(Calendar.MINUTE));
        assertEquals(15, DateUtil.addHours(c, 5).get(Calendar.HOUR_OF_DAY));
        assertEquals("2024-02-05", ymd(DateUtil.addDays(c, 5)));
        assertEquals("2024-02-07", ymd(DateUtil.addWeeks(c, 1)));
        assertEquals("2024-02-29", ymd(DateUtil.addMonths(c, 1)));
        assertEquals("2025-01-31", ymd(DateUtil.addYears(c, 1)));
        assertEquals(31, c.get(Calendar.DAY_OF_MONTH));

        assertThrows(IllegalArgumentException.class, () -> DateUtil.addDays((Date) null, 1));
        assertThrows(IllegalArgumentException.class, () -> DateUtil.addDays((Calendar) null, 1));
    }

    @Test
    void subtracting() {
        final Calendar early = new GregorianCalendar(2024, 0, 1, 8, 0, 0);
        final Calendar late = new GregorianCalendar(2024, 0, 2, 20, 0, 0);
        assertEquals(36L * 3600 * 1000, DateUtil.subtract(late, early, true));
        assertEquals(24L * 3600 * 1000, DateUtil.subtract(late, early, false));
        assertEquals(36L * 3600 * 1000, DateUtil.subtract(late.getTime(), early.getTime(), true));
        assertEquals(-24L * 3600 * 1000, DateUtil.subtract(early.getTime(), late.getTime(), false));
    }
}
