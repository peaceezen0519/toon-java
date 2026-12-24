package dev.toonformat.jtoon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests that a float is written with its own digits, not with those of a double.
 */
@Tag("unit")
class FloatTest {

    private static final float TENTH = 0.1f;
    private static final float PRICE = 19.99f;
    private static final int SEED = 42;
    private static final int COUNT = 10_000;

    record Item(String name, float price) {
    }

    @ParameterizedTest
    @CsvSource({"0.1, 0.1", "19.99, 19.99", "-2.7, -2.7", "100, 100", "-0.0, 0", "1.0E-5, 0.00001",
        "16777216, 16777216"})
    @DisplayName("a single float")
    void single(final float value, final String expected) {
        assertEquals(expected, JToon.encode(value));
    }

    @Test
    @DisplayName("in an array, a list, a map and a record")
    void nested() {
        assertEquals("[2]: 0.1,19.99", JToon.encode(new float[]{TENTH, PRICE}));
        assertEquals("[2]: 0.1,19.99", JToon.encode(List.of(TENTH, PRICE)));
        assertEquals("price: 19.99", JToon.encode(Map.of("price", PRICE)));
        assertEquals("name: tea\nprice: 19.99", JToon.encode(new Item("tea", PRICE)));
    }

    @Test
    @DisplayName("every float can be read back")
    void readBack() {
        final Random random = new Random(SEED);
        for (int i = 0; i < COUNT; i++) {
            final float value = random.nextFloat() * random.nextInt(1, SEED);
            final Number result = assertInstanceOf(Number.class, JToon.decode(JToon.encode(value)));
            assertEquals(value, result.floatValue());
        }
    }
}
