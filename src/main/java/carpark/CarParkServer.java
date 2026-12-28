package carpark;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/** The small application under test: static pages plus a JSON API, all in memory. */
public final class CarParkServer implements AutoCloseable {
    static final int SPACES_PER_ZONE = 2;
    private static final String JQUERY = "/META-INF/resources/webjars/jquery/3.8.0/jquery.min.js";

    record Request(String plate, String entry, String exit, String zone) { }

    record Booking(String reference, String plate, LocalDateTime entry, LocalDateTime exit, Tariff.Zone zone,
                   int price) { }

    private static final class ApiException extends RuntimeException {
        final int status;

        ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private final Gson gson = new Gson();
    private final Map<String, Booking> bookings = new LinkedHashMap<>();
    private final HttpServer http;
    private final Clock clock;
    private int nextReference = 1001;

    public CarParkServer(int port, Clock clock) throws IOException {
        this.clock = clock;
        http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        http.createContext("/", this::handle);
        http.start();
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        CarParkServer server = new CarParkServer(8080, Clock.systemDefaultZone());
        System.out.println("Car park running at " + server.url());
        Thread.currentThread().join();
    }

    public String url() {
        return "http://localhost:" + http.getAddress().getPort() + "/";
    }

    public synchronized void reset() {
        bookings.clear();
    }

    @Override
    public void close() {
        http.stop(0);
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        String route = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
        try {
            switch (route) {
                case "GET /" -> file(exchange, "/web/index.html", "text/html");
                case "GET /app.js" -> file(exchange, "/web/app.js", "text/javascript");
                case "GET /style.css" -> file(exchange, "/web/style.css", "text/css");
                case "GET /jquery.js" -> file(exchange, JQUERY, "text/javascript");
                case "POST /api/quote" -> json(exchange, 200, Map.of("price", price(read(exchange))));
                case "POST /api/bookings" -> json(exchange, 201, view(book(read(exchange))));
                case "POST /api/cancel" -> json(exchange, 200, cancel(exchange));
                default -> throw new ApiException(404, "Not found");
            }
        } catch (ApiException e) {
            json(exchange, e.status, Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException | DateTimeParseException | JsonParseException e) {
            boolean ours = e.getClass() == IllegalArgumentException.class;
            json(exchange, 400, Map.of("error", ours ? e.getMessage() : "Please fill in every field correctly"));
        }
    }

    private Request read(HttpExchange exchange) throws IOException {
        Request r = gson.fromJson(body(exchange), Request.class);
        if (r == null || r.entry() == null || r.exit() == null || r.zone() == null) {
            throw new ApiException(400, "Please fill in every field correctly");
        }
        return r;
    }

    private int price(Request r) {
        return Tariff.price(LocalDateTime.parse(r.entry()), LocalDateTime.parse(r.exit()), zone(r),
                LocalDate.now(clock));
    }

    private static Tariff.Zone zone(Request r) {
        try {
            return Tariff.Zone.valueOf(r.zone());
        } catch (IllegalArgumentException e) {
            throw new ApiException(400, "Unknown zone");
        }
    }

    private Booking book(Request r) {
        int price = price(r);
        String plate = r.plate() == null ? "" : r.plate().replaceAll("[\\s-]", "").toUpperCase();
        if (!plate.matches("[A-Z]{2}\\d{2}[A-Z]{1,2}\\d{4}")) {
            throw new ApiException(400, "Enter a number plate like MH12AB1234");
        }
        LocalDateTime entry = LocalDateTime.parse(r.entry());
        LocalDateTime exit = LocalDateTime.parse(r.exit());
        // Overlapping bookings are counted together: slightly cautious, but it can never oversell.
        long taken = bookings.values().stream()
                .filter(b -> b.zone() == zone(r) && b.entry().isBefore(exit) && b.exit().isAfter(entry)).count();
        if (taken >= SPACES_PER_ZONE) {
            throw new ApiException(409, "This zone is full for the selected time");
        }
        Booking booking = new Booking("CP" + nextReference++, plate, entry, exit, zone(r), price);
        bookings.put(booking.reference(), booking);
        return booking;
    }

    private Map<String, Object> cancel(HttpExchange exchange) throws IOException {
        Map<?, ?> body = gson.fromJson(body(exchange), Map.class);
        Object reference = body == null ? null : body.get("reference");
        if (bookings.remove(String.valueOf(reference)) == null) {
            throw new ApiException(404, "Booking not found");
        }
        return Map.of("cancelled", reference);
    }

    private static Map<String, Object> view(Booking b) {
        return Map.of("reference", b.reference(), "plate", b.plate(), "zone", b.zone().name(), "price", b.price());
    }

    private static String body(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void json(HttpExchange exchange, int status, Object value) throws IOException {
        send(exchange, status, "application/json", gson.toJson(value).getBytes(StandardCharsets.UTF_8));
    }

    private static void file(HttpExchange exchange, String resource, String type) throws IOException {
        try (InputStream in = CarParkServer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new ApiException(404, "Not found");
            }
            send(exchange, 200, type, in.readAllBytes());
        }
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] bytes) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
