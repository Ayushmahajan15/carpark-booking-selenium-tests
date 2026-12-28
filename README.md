# Car Park Booking UI Tests

[![tests](https://github.com/Ayushmahajan15/carpark-booking-selenium-tests/actions/workflows/tests.yml/badge.svg)](https://github.com/Ayushmahajan15/carpark-booking-selenium-tests/actions/workflows/tests.yml)

Selenium tests for an airport car park booking page. The page (HTML5, jQuery, AJAX) and its small Java server are
included, so the tests do not depend on an outside demo site.

**Stack:** Java 17, Selenium 4, JUnit 5, Maven, jQuery

![Booking page](docs/page.png)

## Run it

Needs JDK 17 or newer and Chrome or Edge. Selenium fetches the matching driver.

```
./mvnw verify                                  # headless Chrome
./mvnw verify -Dbrowser=edge -Dheadless=false  # watch it in Edge
./mvnw compile exec:java                       # try the page: http://localhost:8080
```

On Windows use `mvnw.cmd`.

## How the suite is built

- **Test pyramid**: detailed price cases run as fast unit tests from [prices.csv](src/test/resources/prices.csv);
  browser tests cover only what a user sees and does. 16 of each.
- **Page object**: [BookingPage](src/test/java/carpark/pages/BookingPage.java) holds the locators and waits for the booking form.
- **No sleeps**: each action waits for the page's own response.
- **Repeatable**: fixed clock, random port and empty data for every test.
- **Screenshots** of failed tests are saved in `target/screenshots` and uploaded by CI.

Test cases, including manual ones: [docs/TEST_CASES.md](docs/TEST_CASES.md)
