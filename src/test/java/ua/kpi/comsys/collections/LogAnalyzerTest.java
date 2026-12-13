package ua.kpi.comsys.collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogAnalyzerTest {

    private LogAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new LogAnalyzer();
    }

    @Test
    @DisplayName("getUniqueIps throws IllegalArgumentException when logLines is null")
    void shouldThrowWhenGetUniqueIpsReceivesNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.getUniqueIps(null)
        );
        assertEquals("logLines cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("getTopIps throws IllegalArgumentException when logLines is null")
    void shouldThrowWhenGetTopIpsReceivesNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.getTopIps(null, 3)
        );
        assertEquals("logLines cannot be null", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    @DisplayName("getTopIps throws IllegalArgumentException when topN is zero or negative")
    void shouldThrowWhenTopNIsNotPositive(int invalidTopN) {
        List<String> logs = List.of(
                "127.0.0.1 ident alice [01/May/2025:07:20:10 +0000] \"GET /index.html HTTP/1.1\" 200 9481"
        );
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.getTopIps(logs, invalidTopN)
        );
        assertEquals("topN must be greater than 0", ex.getMessage());
    }

    @Test
    @DisplayName("getUniqueIps returns unique IPs and ignores invalid or null lines")
    void shouldExtractUniqueIpsAndIgnoreMalformedLines() {
        List<String> logs = Arrays.asList(
                "127.0.0.1 ident alice [01/May/2025:07:20:10 +0000] \"GET /index.html HTTP/1.1\" 200 9481",
                "192.168.1.10 - frank [10/Oct/2025:13:55:36 -0700] \"POST /login HTTP/1.1\" 201 512",
                "127.0.0.1 - - [01/May/2025:07:25:00 +0000] \"HEAD /health HTTP/1.1\" 204 -",
                "invalid log format line",
                "999.999.999.999 - - [01/May/2025:07:20:10 +0000] \"GET / HTTP/1.1\" 200 100",
                "",
                "   ",
                null
        );

        Set<String> result = analyzer.getUniqueIps(logs);

        assertEquals(Set.of("127.0.0.1", "192.168.1.10"), result);
    }

    @Test
    @DisplayName("getUniqueIps returns empty set for empty list or when all lines are invalid")
    void shouldReturnEmptySetWhenNoValidLogs() {
        assertTrue(analyzer.getUniqueIps(Collections.emptyList()).isEmpty());
        assertTrue(analyzer.getUniqueIps(List.of("malformed", "127.0.0.1 missing fields")).isEmpty());
    }

    @Test
    @DisplayName("getTopIps sorts by frequency descending and applies lexicographical tie-breaking")
    void shouldSortByFrequencyAndBreakTiesAlphabetically() {
        List<String> logs = List.of(
                "192.168.0.5 - - [01/May/2025:07:20:10 +0000] \"GET /a HTTP/1.1\" 200 100",
                "192.168.0.5 - - [01/May/2025:07:20:11 +0000] \"GET /b HTTP/1.1\" 200 100",
                "192.168.0.5 - - [01/May/2025:07:20:12 +0000] \"GET /c HTTP/1.1\" 200 100",
                "10.0.0.2 - - [01/May/2025:07:20:13 +0000] \"GET /a HTTP/1.1\" 200 100",
                "10.0.0.2 - - [01/May/2025:07:20:14 +0000] \"GET /b HTTP/1.1\" 200 100",
                "10.0.0.1 - - [01/May/2025:07:20:15 +0000] \"GET /a HTTP/1.1\" 200 100",
                "10.0.0.1 - - [01/May/2025:07:20:16 +0000] \"GET /b HTTP/1.1\" 200 100",
                "172.16.0.1 - - [01/May/2025:07:20:17 +0000] \"GET /a HTTP/1.1\" 200 100",
                "172.16.0.1 - - [01/May/2025:07:20:18 +0000] \"GET /b HTTP/1.1\" 200 100",
                "127.0.0.1 - - [01/May/2025:07:20:19 +0000] \"GET /a HTTP/1.1\" 200 100"
        );

        // Frequencies: 192.168.0.5 (3), 10.0.0.1 (2), 10.0.0.2 (2), 172.16.0.1 (2), 127.0.0.1 (1)
        List<String> top3 = analyzer.getTopIps(logs, 3);

        assertEquals(List.of("192.168.0.5", "10.0.0.1", "10.0.0.2"), top3);
    }

    @Test
    @DisplayName("getTopIps returns all available IPs when unique IP count is less than topN")
    void shouldReturnAllIpsWhenUniqueCountIsLessThanTopN() {
        List<String> logs = List.of(
                "10.0.0.2 - - [01/May/2025:07:20:10 +0000] \"GET / HTTP/1.1\" 200 120",
                "10.0.0.1 - - [01/May/2025:07:20:11 +0000] \"GET / HTTP/1.1\" 200 120",
                "10.0.0.1 - - [01/May/2025:07:20:12 +0000] \"GET / HTTP/1.1\" 200 120"
        );

        List<String> result = analyzer.getTopIps(logs, 10);

        assertEquals(List.of("10.0.0.1", "10.0.0.2"), result);
    }

    @Test
    @DisplayName("getTopIps returns empty list when no valid log lines exist")
    void shouldReturnEmptyListWhenNoValidLogsForTopIps() {
        List<String> logs = List.of("corrupted line", "another bad line");
        assertTrue(analyzer.getTopIps(logs, 5).isEmpty());
    }
}
