package dev.toonformat.jtoon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests numbers that don't fit in a Long or a Double.
 */
@Tag("unit")
class BigNumbersTest {

    private static final double TWO_TO_THE_63 = 0x1p63;
    private static final int MOST_DIGITS = 1000;

    @ParameterizedTest
    @ValueSource(strings = {"9223372036854775808", "-9223372036854775809", "99999999999999999999"})
    @DisplayName("an integer larger than a Long is a BigInteger")
    void bigInteger(final String number) {
        assertEquals(new BigInteger(number), JToon.decode(number));
    }

    @ParameterizedTest
    @ValueSource(strings = {"9223372036854775807", "-9223372036854775808", "999999999999999999",
        "1000000000000000000", "0"})
    @DisplayName("an integer that fits in a Long is a Long")
    void fitsInLong(final String number) {
        assertEquals(Long.valueOf(number), JToon.decode(number));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e400", "-1e400", "1.5E+309"})
    @DisplayName("a number larger than a Double is a BigDecimal, not infinity")
    void bigDecimal(final String number) {
        assertEquals(new BigDecimal(number), JToon.decode(number));
    }

    @Test
    @DisplayName("2^63 does not become Long.MAX_VALUE, which is one less")
    void twoToThe63() {
        // The digits of Double.toString, which are enough to read the same double again
        assertEquals("9223372036854776000", JToon.encode(TWO_TO_THE_63));
        assertEquals(TWO_TO_THE_63, ((Number) JToon.decode(JToon.encode(TWO_TO_THE_63))).doubleValue());
        assertEquals(TWO_TO_THE_63, JToon.decode("9223372036854775808.0"));
        assertEquals("-9223372036854775808", JToon.encode(-TWO_TO_THE_63));
    }

    @Test
    @DisplayName("a number stays a number from JSON to TOON and back")
    void jsonRoundTrip() {
        final String json = "{\"id\":12345678901234567890,\"ids\":[1,99999999999999999999]}";
        assertEquals(json, JToon.decodeToJson(JToon.encodeJson(json)));
    }

    @Test
    @DisplayName("a big number in quotes stays a string")
    void quoted() {
        assertEquals("99999999999999999999", JToon.decode("\"99999999999999999999\""));
    }

    @Test
    @DisplayName("a number with more than 1000 digits stays a string")
    void tooLong() {
        final String longest = "9".repeat(MOST_DIGITS);
        assertEquals(new BigInteger(longest), JToon.decode(longest));
        assertEquals(longest + "9", JToon.decode(longest + "9"));
        assertEquals(new BigDecimal("1e999"), JToon.decode("1e999"));
        assertEquals("1e1000", JToon.decode("1e1000"));
        assertEquals("1e999999999", JToon.decode("1e999999999"));
        assertEquals("1e99999999999", JToon.decode("1e99999999999"));
    }
}
