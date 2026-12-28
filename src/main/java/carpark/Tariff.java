package carpark;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Parking price in whole rupees. */
public final class Tariff {
    public enum Zone { STANDARD, PREMIUM }

    static final int FIRST_TWO_HOURS = 100;
    static final int EXTRA_HOUR = 40;
    static final int DAY_CAP = 500;

    private Tariff() { }

    public static int price(LocalDateTime entry, LocalDateTime exit, Zone zone, LocalDate today) {
        if (!exit.isAfter(entry)) {
            throw new IllegalArgumentException("Exit must be after entry");
        }
        if (entry.toLocalDate().isBefore(today)) {
            throw new IllegalArgumentException("Entry must not be in the past");
        }
        long minutes = Duration.between(entry, exit).toMinutes();
        long hours = (minutes + 59) / 60; // a started hour is charged in full
        long total = hours / 24 * DAY_CAP + partDay(hours % 24);
        if (zone == Zone.PREMIUM) {
            total = total * 3 / 2;
        }
        if (ChronoUnit.DAYS.between(today, entry.toLocalDate()) >= 14) {
            total = total * 9 / 10; // booked two weeks ahead
        }
        return Math.toIntExact(total);
    }

    private static long partDay(long hours) {
        if (hours == 0) {
            return 0;
        }
        return Math.min(DAY_CAP, FIRST_TWO_HOURS + Math.max(0, hours - 2) * EXTRA_HOUR);
    }
}
