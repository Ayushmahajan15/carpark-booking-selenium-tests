package carpark.pages;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page object: the only class that knows the page's locators and waiting rules. */
public final class BookingPage {
    private static final By PLATE = By.id("plate");
    private static final By ZONE = By.id("zone");
    private static final By QUOTE = By.id("quote");
    private static final By BOOK = By.id("book");
    private static final By PRICE = By.id("price");
    private static final By ERROR = By.id("error");
    private static final By ROWS = By.cssSelector("#bookings tr");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BookingPage(WebDriver driver, String url) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(url);
    }

    public BookingPage plate(String value) {
        WebElement field = driver.findElement(PLATE);
        field.clear();
        field.sendKeys(value);
        return this;
    }

    public BookingPage stay(LocalDateTime entry, LocalDateTime exit) {
        setDate("entry", entry);
        setDate("exit", exit);
        return this;
    }

    public BookingPage zone(String value) {
        new Select(driver.findElement(ZONE)).selectByValue(value);
        return this;
    }

    public BookingPage quote() {
        return clickAndWait(driver.findElement(QUOTE));
    }

    public BookingPage book() {
        return clickAndWait(driver.findElement(BOOK));
    }

    public BookingPage cancel(int row) {
        return clickAndWait(rows().get(row).findElement(By.className("cancel")));
    }

    public String message() { return driver.findElement(PRICE).getText(); }

    public String error() { return driver.findElement(ERROR).getText(); }

    public int bookingCount() { return rows().size(); }

    /** Cell text of one booking: reference, plate, zone, price. */
    public List<String> booking(int row) {
        return rows().get(row).findElements(By.tagName("td")).stream().limit(4).map(WebElement::getText).toList();
    }

    private List<WebElement> rows() { return driver.findElements(ROWS); }

    /** The typing format of date inputs depends on the browser's language, so the value is set directly. */
    private void setDate(String id, LocalDateTime value) {
        ((JavascriptExecutor) driver).executeScript(
                "document.getElementById(arguments[0]).value = arguments[1]", id, value.toString());
    }

    /** Every action ends with a message or an error, so wait for that instead of sleeping. */
    private BookingPage clickAndWait(WebElement button) {
        button.click();
        wait.until(d -> d.findElement(BOOK).isEnabled() && !(message() + error()).isEmpty());
        return this;
    }
}
