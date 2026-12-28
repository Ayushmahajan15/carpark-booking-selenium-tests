package carpark;

import carpark.pages.BookingPage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/** One server and one browser per class; data and page are fresh for every test. */
abstract class UiTestBase {
    /** The application's clock is fixed at this moment. */
    static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 1, 9, 0);

    static CarParkServer server;
    static WebDriver driver;
    BookingPage page;

    @RegisterExtension
    static final AfterTestExecutionCallback SCREENSHOT_ON_FAILURE = context -> {
        if (context.getExecutionException().isPresent()) {
            Path folder = Files.createDirectories(Path.of("target", "screenshots"));
            String name = context.getRequiredTestMethod().getName() + "-" + System.nanoTime() + ".png";
            Files.write(folder.resolve(name), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        }
    };

    @BeforeAll
    static void start() throws IOException {
        server = new CarParkServer(0, Clock.fixed(Instant.parse("2026-06-01T09:00:00Z"), ZoneOffset.UTC));
        driver = createDriver(System.getProperty("browser", "chrome"), Boolean.getBoolean("headless"));
    }

    @AfterAll
    static void stop() {
        if (driver != null) driver.quit();
        if (server != null) server.close();
    }

    @BeforeEach
    void openPage() {
        server.reset();
        page = new BookingPage(driver, server.url());
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        String[] args = headless ? new String[] {"--headless=new", "--window-size=1280,900"} : new String[0];
        return switch (browser) {
            case "chrome" -> new ChromeDriver(new ChromeOptions().addArguments(args));
            case "edge" -> new EdgeDriver(new EdgeOptions().addArguments(args));
            default -> throw new IllegalArgumentException("browser must be chrome or edge, not " + browser);
        };
    }
}
