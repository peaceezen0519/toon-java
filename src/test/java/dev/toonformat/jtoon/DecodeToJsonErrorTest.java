package dev.toonformat.jtoon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests that decodeToJson says what is wrong, just like decode.
 */
@Tag("unit")
class DecodeToJsonErrorTest {

    @ParameterizedTest
    @ValueSource(strings = {"a: 1\na: 2", "tags[3]: a,b", "  a: 1", "name: \"Ada", "users[1]{id,name}:\n  1"})
    @DisplayName("the message has the reason that decode gives")
    void messageHasTheReason(final String toon) {
        final Exception decode = assertThrows(IllegalArgumentException.class, () -> JToon.decode(toon));
        final Exception toJson = assertThrows(IllegalArgumentException.class, () -> JToon.decodeToJson(toon));
        assertEquals("Failed to convert decoded value to JSON: " + decode.getMessage(), toJson.getMessage());
    }
}
