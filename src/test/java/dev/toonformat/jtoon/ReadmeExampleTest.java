package dev.toonformat.jtoon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests that the example in the README gives the output shown there.
 */
@Tag("unit")
class ReadmeExampleTest {

    record Reading(String sensor, float value, double change, Date at) {
    }

    record Report(long id, List<Reading> readings) {
    }

    @Test
    @SuppressWarnings({"JavaUtilDate", "checkstyle:MagicNumber"})
    @DisplayName("the example in the README")
    void example() throws IOException {
        final Date at = Date.from(Instant.parse("2026-03-01T23:30:00Z"));
        final Report report = new Report(7, List.of(
            new Reading("kitchen", 21.7f, 0.2, at),
            new Reading("garden", 4.1f, Double.NaN, at)));

        final String toon = JToon.encode(report);
        final String json = JToon.decodeToJson(toon);

        final String example = Files.readString(Path.of("README.md")).split("### Example\n", 2)[1];
        assertEquals(block(example, "yaml"), toon + "\n");
        assertEquals(block(example, "json"), json.replace("[{", "[\n  {").replace("},{", "},\n  {")
            .replace("}]", "}\n]") + "\n");
        assertTrue(example.contains("new Reading(\"garden\", 4.1f, Double.NaN, at)"));
    }

    private static String block(final String text, final String language) {
        return text.split("```" + language + "\n", 2)[1].split("```", 2)[0];
    }
}
