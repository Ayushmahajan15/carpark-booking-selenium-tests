package carpark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Fast tests carry the detailed price cases, so the slower browser tests can stay few. */
class TariffTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    @ParameterizedTest(name = "{0} min, {1}, {2} days ahead -> {3}")
    @DisplayName("TC-U-01 price table")
    @CsvFileSource(resources = "/prices.csv", numLinesToSkip = 1)
    void prices(int minutes, Tariff.Zone zone, int daysAhead, int expected) {
        LocalDateTime entry = TODAY.plusDays(daysAhead).atTime(9, 0);
        assertEquals(expected, Tariff.price(entry, entry.plusMinutes(minutes), zone, TODAY));
    }

    @Test
    @DisplayName("TC-U-02 impossible dates are rejected")
    void invalid() {
        LocalDateTime entry = TODAY.atTime(9, 0);
        assertThrows(IllegalArgumentException.class,
                () -> Tariff.price(entry, entry, Tariff.Zone.STANDARD, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> Tariff.price(entry.minusDays(1), entry, Tariff.Zone.STANDARD, TODAY));
    }
}
