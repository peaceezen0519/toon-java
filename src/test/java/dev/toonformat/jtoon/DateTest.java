package dev.toonformat.jtoon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/**
 * Tests that a java.util.Date keeps its time, in every time zone.
 */
@Tag("unit")
@SuppressWarnings("JavaUtilDate")
class DateTest {

    private static final Instant INSTANT = Instant.parse("2026-03-01T23:30:15.250Z");

    @Test
    @DisplayName("a date is written with its time")
    void keepsTheTime() {
        assertEquals("at: \"2026-03-01T23:30:15.250Z\"", JToon.encode(Map.of("at", Date.from(INSTANT))));
    }

    @Test
    @DisplayName("a date is written like the same Instant")
    void sameAsInstant() {
        assertEquals(JToon.encode(INSTANT), JToon.encode(Date.from(INSTANT)));
    }

    @Test
    @ResourceLock(Resources.TIME_ZONE)
    @DisplayName("the time zone of the computer makes no difference")
    void sameInEveryTimeZone() {
        final TimeZone before = TimeZone.getDefault();
        try {
            for (final String zone : new String[]{"UTC", "Asia/Tokyo", "America/Los_Angeles"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                assertEquals("\"2026-03-01T23:30:15.250Z\"", JToon.encode(Date.from(INSTANT)), zone);
            }
        } finally {
            TimeZone.setDefault(before);
        }
    }
}
