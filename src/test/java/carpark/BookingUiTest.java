package carpark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;

class BookingUiTest extends UiTestBase {
    private static final String FULL = "This zone is full for the selected time";
    private static final String BAD_PLATE = "Enter a number plate like MH12AB1234";

    @ParameterizedTest(name = "{0}h {1} -> ₹{2}")
    @DisplayName("TC-UI-01 the price shown matches the tariff")
    @CsvSource({"2,STANDARD,100", "5,STANDARD,220", "5,PREMIUM,330", "24,STANDARD,500"})
    void showsPrice(int hours, String zone, int price) {
        page.stay(NOW.plusDays(1), NOW.plusDays(1).plusHours(hours)).zone(zone).quote();
        assertEquals("Price: ₹" + price, page.message());
        assertEquals(0, page.bookingCount(), "a quote must not create a booking");
    }

    @Test
    @DisplayName("TC-UI-02 a booking appears in the table with a tidied number plate")
    void books() {
        page.plate("mh 12-ab 1234").stay(NOW.plusDays(1), NOW.plusDays(1).plusHours(3)).zone("PREMIUM").book();
        assertEquals(1, page.bookingCount());
        List<String> row = page.booking(0);
        assertTrue(row.get(0).matches("CP\\d+"), row.toString());
        assertEquals(List.of("MH12AB1234", "PREMIUM", "₹210"), row.subList(1, 4));
        assertEquals("Booked: " + row.get(0), page.message());
    }

    @ParameterizedTest(name = "\"{0}\"")
    @DisplayName("TC-UI-03 invalid number plates are refused")
    @ValueSource(strings = {"", "ABC", "MH12AB123", "MH12AB12345", "<b>MH12AB1234</b>"})
    void invalidPlate(String plate) {
        page.plate(plate).stay(NOW.plusDays(1), NOW.plusDays(2)).book();
        assertEquals(BAD_PLATE, page.error());
        assertEquals(0, page.bookingCount());
    }

    @Test
    @DisplayName("TC-UI-04 impossible dates are explained to the user")
    void invalidDates() {
        page.stay(NOW.plusDays(2), NOW.plusDays(1)).quote();
        assertEquals("Exit must be after entry", page.error());
        page.stay(NOW.minusDays(1), NOW.plusDays(1)).quote();
        assertEquals("Entry must not be in the past", page.error());
    }

    @Test
    @DisplayName("TC-UI-05 empty form shows a helpful message")
    void emptyForm() {
        page.quote();
        assertEquals("Please fill in every field correctly", page.error());
    }

    @Test
    @DisplayName("TC-UI-06 a full zone refuses a third car, but the other zone still accepts it")
    void fullZone() {
        page.stay(NOW.plusDays(1), NOW.plusDays(2));
        page.plate("MH12AB0001").book();
        page.plate("MH12AB0002").book();
        page.plate("MH12AB0003").book();
        assertEquals(FULL, page.error());
        assertEquals(2, page.bookingCount());
        page.zone("PREMIUM").book();
        assertEquals("", page.error());
        assertEquals(3, page.bookingCount());
    }

    @Test
    @DisplayName("TC-UI-07 cancelling removes the row and frees the space")
    void cancelFreesSpace() {
        page.stay(NOW.plusDays(1), NOW.plusDays(2));
        page.plate("MH12AB0001").book();
        page.plate("MH12AB0002").book();
        page.cancel(0);
        assertEquals("Booking cancelled", page.message());
        assertEquals("MH12AB0002", page.booking(0).get(1));
        page.plate("MH12AB0003").book();
        assertEquals(2, page.bookingCount());
    }

    @Test
    @DisplayName("TC-UI-08 an old error disappears after a successful action")
    void errorClears() {
        page.stay(NOW.plusDays(1), NOW.plusDays(2)).plate("bad").book();
        assertEquals(BAD_PLATE, page.error());
        page.plate("MH12AB1234").book();
        assertEquals("", page.error());
    }

    @Test
    @DisplayName("TC-UI-09 every form field has a visible label")
    void labels() {
        for (String id : List.of("plate", "entry", "exit", "zone")) {
            assertTrue(driver.findElement(By.cssSelector("label[for='" + id + "']")).isDisplayed(), id);
        }
    }
}
