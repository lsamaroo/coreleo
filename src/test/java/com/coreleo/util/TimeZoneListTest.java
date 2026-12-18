package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import org.junit.jupiter.api.Test;

import com.coreleo.util.TimeZoneList.TimeZoneWithDisplayNames;

class TimeZoneListTest {

    private final TimeZoneList list = TimeZoneList.getInstance();

    @Test
    void isASingleton() {
        assertSame(this.list, TimeZoneList.getInstance());
    }

    @Test
    void mapsWindowsNamesToJavaIds() {
        assertEquals("America/New_York", this.list.getJavaTimeZoneId("Eastern Standard Time"));
        assertEquals("America/Chicago", this.list.getJavaTimeZoneId("Central Standard Time"));
        assertEquals("America/Denver", this.list.getJavaTimeZoneId("Mountain Standard Time"));
        assertEquals("America/Los_Angeles", this.list.getJavaTimeZoneId("Pacific Standard Time"));
        assertEquals("Asia/Tokyo", this.list.getJavaTimeZoneId("Tokyo Standard Time"));
        assertNull(this.list.getJavaTimeZoneId("No Such Standard Time"));
        assertNull(this.list.getJavaTimeZoneId(null));
    }

    @Test
    void mapsJavaIdsToWindowsNames() {
        assertEquals("Eastern Standard Time", this.list.getWindowsStandardName("America/New_York"));
        assertEquals("Pacific Standard Time", this.list.getWindowsStandardName("America/Los_Angeles"));
        assertNull(this.list.getWindowsStandardName("Nowhere/Land"));
    }

    @Test
    void namesTheDefaultTimeZone() {
        final TimeZone saved = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Chicago"));
            assertEquals("Central Standard Time", this.list.getWindowStandardNameDefaultTimezone());
            TimeZone.setDefault(TimeZone.getTimeZone("Nowhere/Land"));
            assertNull(this.list.getWindowStandardNameDefaultTimezone());
        } finally {
            TimeZone.setDefault(saved);
        }
    }

    @Test
    void validatesWindowsNames() {
        assertTrue(TimeZoneList.isValidWindowsStandardName("Eastern Standard Time"));
        assertFalse(TimeZoneList.isValidWindowsStandardName("eastern standard time"));
        assertFalse(TimeZoneList.isValidWindowsStandardName("America/New_York"));
        assertFalse(TimeZoneList.isValidWindowsStandardName(null));
    }

    @Test
    void listsZonesSortedByOffsetThenName() {
        final List<TimeZoneWithDisplayNames> zones = this.list.getTimeZones();
        assertFalse(zones.isEmpty());
        for (int i = 1; i < zones.size(); i++) {
            final TimeZoneWithDisplayNames before = zones.get(i - 1);
            final TimeZoneWithDisplayNames after = zones.get(i);
            final int offsets = Integer.compare(before.getTimeZone().getRawOffset(), after.getTimeZone().getRawOffset());
            assertTrue(offsets < 0 || (offsets == 0 && before.getDisplayName().compareTo(after.getDisplayName()) <= 0),
                    before.getDisplayName() + " before " + after.getDisplayName());
        }
    }

    @Test
    void everyListedZoneIsUsable() {
        final Set<String> windowsNames = new HashSet<>();
        for (final TimeZoneWithDisplayNames zone : this.list.getTimeZones()) {
            assertNotNull(zone.getTimeZone());
            assertFalse(StringUtil.isEmpty(zone.getDisplayName()), zone.getStandardDisplayName());
            assertFalse(StringUtil.isEmpty(zone.getStandardDisplayName()));
            assertTrue(TimeZoneList.isValidWindowsStandardName(zone.getStandardDisplayName()));
            windowsNames.add(zone.getStandardDisplayName());
        }
        assertEquals(windowsNames.size(), this.list.getTimeZones().size(), "each Windows name is listed once");
    }

    @Test
    void mainPrintsTheList() {
        TimeZoneList.main(new String[0]);
    }
}
