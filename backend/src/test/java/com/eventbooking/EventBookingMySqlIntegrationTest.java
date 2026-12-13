package com.eventbooking;

import static org.assertj.core.api.Assertions.assertThat;

import com.eventbooking.dto.response.AuthResponse;
import com.eventbooking.dto.response.AdminDashboardResponse;
import com.eventbooking.dto.response.BookingResponse;
import com.eventbooking.dto.response.EventResponse;
import com.eventbooking.entity.AppUser;
import com.eventbooking.entity.Event;
import com.eventbooking.enums.UserRole;
import com.eventbooking.repository.BookingRepository;
import com.eventbooking.repository.EventRepository;
import com.eventbooking.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/**
 * Opt-in integration coverage against a dedicated MySQL schema. Run with
 * -Dmysql.integration=true and MYSQL_TEST_DB_USERNAME / MYSQL_TEST_DB_PASSWORD.
 */
@EnabledIfSystemProperty(named = "mysql.integration", matches = "true")
@ActiveProfiles("mysql-it")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EventBookingMySqlIntegrationTest {
    private static final String ADMIN_EMAIL = "integration-admin@example.test";
    private static final String ADMIN_PASSWORD = "Integration-Admin-Password-123!";

    @LocalServerPort private int port;
    @Autowired private TestRestTemplate http;
    @Autowired private UserRepository users;
    @Autowired private EventRepository events;
    @Autowired private BookingRepository bookings;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    @BeforeEach
    void clearDatabaseAndSeedAdmin() {
        bookings.deleteAllInBatch();
        events.deleteAllInBatch();
        users.deleteAllInBatch();
        users.save(new AppUser("Integration Admin", ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD), UserRole.ADMIN));
    }

    @Test
    void controllersAndRepositoriesSupportAuthenticatedEventAndBookingLifecycle() {
        AuthResponse attendee = register("Attendee", uniqueEmail(), "Test-Password-123!");
        assertThat(attendee.user().role()).isEqualTo(UserRole.USER);

        ResponseEntity<EventResponse> unauthenticatedCreate = exchange(
                HttpMethod.POST, "/api/events", eventPayload("Unauthorized"), null, EventResponse.class);
        assertThat(unauthenticatedCreate.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        ResponseEntity<EventResponse> forbiddenCreate = exchange(
                HttpMethod.POST, "/api/events", eventPayload("Forbidden"), attendee.token(), EventResponse.class);
        assertThat(forbiddenCreate.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        ResponseEntity<String> forbiddenDashboard = exchange(
                HttpMethod.GET, "/api/admin/dashboard", null, attendee.token(), String.class);
        assertThat(forbiddenDashboard.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        ResponseEntity<String> forbiddenEvents = exchange(
                HttpMethod.GET, "/api/admin/events", null, attendee.token(), String.class);
        assertThat(forbiddenEvents.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        ResponseEntity<String> forbiddenBookingList = exchange(
                HttpMethod.GET, "/api/admin/bookings", null, attendee.token(), String.class);
        assertThat(forbiddenBookingList.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD).token();
        EventResponse created = exchange(HttpMethod.POST, "/api/events", eventPayload("MySQL Lifecycle"),
                adminToken, EventResponse.class).getBody();
        assertThat(created).isNotNull();
        assertThat(created.availableSeats()).isEqualTo(5);
        ResponseEntity<String> adminEvents = exchange(HttpMethod.GET, "/api/admin/events?page=0&size=10",
                null, adminToken, String.class);
        assertThat(adminEvents.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminEvents.getBody()).contains("MySQL Lifecycle");
        AdminDashboardResponse emptyDashboard = exchange(HttpMethod.GET, "/api/admin/dashboard",
                null, adminToken, AdminDashboardResponse.class).getBody();
        assertThat(emptyDashboard).isNotNull();
        assertThat(emptyDashboard.totalEvents()).isEqualTo(1);
        assertThat(emptyDashboard.totalBookings()).isZero();
        assertThat(emptyDashboard.availableTickets()).isEqualTo(5);

        ResponseEntity<String> search = exchange(HttpMethod.GET,
                "/api/events/search?category=Integration&venue=Test+Hall&minPrice=20&maxPrice=30",
                null, null, String.class);
        assertThat(search.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(search.getBody()).contains("MySQL Lifecycle");

        BookingResponse booked = exchange(HttpMethod.POST, "/api/events/" + created.id() + "/book",
                Map.of("tickets", 2), attendee.token(), BookingResponse.class).getBody();
        assertThat(booked).isNotNull();
        assertThat(booked.totalPrice()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(bookings.count()).isEqualTo(1);
        assertThat(events.findById(created.id()).orElseThrow().getAvailableSeats()).isEqualTo(3);
        AdminDashboardResponse bookedDashboard = exchange(HttpMethod.GET, "/api/admin/dashboard",
                null, adminToken, AdminDashboardResponse.class).getBody();
        assertThat(bookedDashboard).isNotNull();
        assertThat(bookedDashboard.confirmedBookings()).isEqualTo(1);
        assertThat(bookedDashboard.ticketsSold()).isEqualTo(2);
        assertThat(bookedDashboard.availableTickets()).isEqualTo(3);
        assertThat(bookedDashboard.confirmedRevenue()).isEqualByComparingTo("50.00");
        ResponseEntity<String> allBookings = exchange(HttpMethod.GET, "/api/admin/bookings?page=0&size=10",
                null, adminToken, String.class);
        assertThat(allBookings.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(allBookings.getBody()).contains(attendee.user().email(), "MySQL Lifecycle", "CONFIRMED");

        AuthResponse other = register("Other Attendee", uniqueEmail(), "Other-Password-123!");
        ResponseEntity<String> crossUserCancel = exchange(HttpMethod.POST,
                "/api/bookings/" + booked.id() + "/cancel", null, other.token(), String.class);
        assertThat(crossUserCancel.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        BookingResponse cancelled = exchange(HttpMethod.POST, "/api/bookings/" + booked.id() + "/cancel",
                null, attendee.token(), BookingResponse.class).getBody();
        assertThat(cancelled).isNotNull();
        assertThat(cancelled.status().name()).isEqualTo("CANCELLED");
        ResponseEntity<String> secondCancel = exchange(HttpMethod.POST,
                "/api/bookings/" + booked.id() + "/cancel", null, attendee.token(), String.class);
        assertThat(secondCancel.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(events.findById(created.id()).orElseThrow().getAvailableSeats()).isEqualTo(5);
        AdminDashboardResponse cancelledDashboard = exchange(HttpMethod.GET, "/api/admin/dashboard",
                null, adminToken, AdminDashboardResponse.class).getBody();
        assertThat(cancelledDashboard).isNotNull();
        assertThat(cancelledDashboard.cancelledBookings()).isEqualTo(1);
        assertThat(cancelledDashboard.confirmedBookings()).isZero();
        assertThat(cancelledDashboard.availableTickets()).isEqualTo(5);
    }

    @Test
    void concurrentHttpRequestsCannotOversellAndDuplicateCancellationRestoresOnce() throws Exception {
        AuthResponse attendee = register("Concurrent Attendee", uniqueEmail(), "Test-Password-123!");
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD).token();
        EventResponse event = exchange(HttpMethod.POST, "/api/events", eventPayload("Concurrent Inventory", 2),
                adminToken, EventResponse.class).getBody();
        assertThat(event).isNotNull();

        List<HttpResponse<String>> bookingResponses = concurrentPosts(
                "/api/events/" + event.id() + "/book", Map.of("tickets", 1), attendee.token(), 10);
        assertThat(bookingResponses.stream().filter(r -> r.statusCode() == 200).toList()).hasSize(2);
        assertThat(bookingResponses.stream().filter(r -> r.statusCode() == 409).toList()).hasSize(8);
        assertThat(events.findById(event.id()).orElseThrow().getAvailableSeats()).isZero();
        assertThat(bookings.count()).isEqualTo(2);

        ResponseEntity<String> myBookings = exchange(HttpMethod.GET, "/api/bookings/me?page=0&size=10",
                null, attendee.token(), String.class);
        assertThat(myBookings.getStatusCode()).isEqualTo(HttpStatus.OK);
        BookingResponse oneBooking = objectMapper.readValue(
                objectMapper.readTree(myBookings.getBody()).get("content").get(0).toString(), BookingResponse.class);
        List<HttpResponse<String>> cancellationResponses = concurrentPosts(
                "/api/bookings/" + oneBooking.id() + "/cancel", null, attendee.token(), 2);
        assertThat(cancellationResponses.stream().filter(r -> r.statusCode() == 200).toList()).hasSize(1);
        assertThat(cancellationResponses.stream().filter(r -> r.statusCode() == 409).toList()).hasSize(1);
        assertThat(events.findById(event.id()).orElseThrow().getAvailableSeats()).isEqualTo(1);
    }

    @Test
    void openApiDocumentsJwtRequirementsRequestExamplesAndErrorResponses() throws Exception {
        ResponseEntity<String> response = exchange(HttpMethod.GET, "/v3/api-docs", null, null, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        var spec = objectMapper.readTree(response.getBody());
        var booking = spec.path("paths").path("/api/events/{id}/book").path("post");

        assertThat(booking.path("security").isArray() && !booking.path("security").isEmpty()
                && booking.path("security").get(0).has("bearerAuth")).isTrue();
        assertThat(spec.path("paths").path("/api/events").path("get").path("security").isMissingNode()).isTrue();
        assertThat(spec.path("paths").path("/api/auth/login").path("post").path("security").isMissingNode()).isTrue();
        var adminSecurity = spec.path("paths").path("/api/admin/dashboard").path("get").path("security");
        assertThat(adminSecurity.isArray() && !adminSecurity.isEmpty()
                && adminSecurity.get(0).has("bearerAuth")).isTrue();
        var adminBookingsSecurity = spec.path("paths").path("/api/admin/bookings").path("get").path("security");
        assertThat(adminBookingsSecurity.isArray() && !adminBookingsSecurity.isEmpty()
                && adminBookingsSecurity.get(0).has("bearerAuth")).isTrue();
        var bookingHistorySecurity = spec.path("paths").path("/api/bookings/me").path("get").path("security");
        assertThat(bookingHistorySecurity.isArray() && !bookingHistorySecurity.isEmpty()
                && bookingHistorySecurity.get(0).has("bearerAuth")).isTrue();
        assertThat(booking.path("requestBody").path("content").path("application/json")
                .path("examples").path("Two tickets").path("value").path("tickets").asInt()).isEqualTo(2);
        assertThat(booking.path("responses").has("400")).isTrue();
        assertThat(booking.path("responses").has("401")).isTrue();
        assertThat(booking.path("responses").has("409")).isTrue();
        assertThat(booking.path("responses").path("400").path("content").path("application/json")
                .path("schema").path("$ref").asText()).isEqualTo("#/components/schemas/ApiError");
        assertThat(booking.path("responses").path("400").path("content").path("application/json")
                .path("examples").path("Invalid ticket quantity").path("value").path("status").asInt()).isEqualTo(400);
        assertThat(booking.path("responses").path("409").path("content").path("application/json")
                .path("schema").path("$ref").asText()).isEqualTo("#/components/schemas/ApiError");
        assertThat(booking.path("responses").path("409").path("content").path("application/json")
                .path("examples").path("Insufficient seats").path("value").path("status").asInt()).isEqualTo(409);
    }

    @Test
    void paginatedEndpointsExposeStablePageMetadata() throws Exception {
        ResponseEntity<String> publicEvents = exchange(HttpMethod.GET, "/api/events?page=0&size=10",
                null, null, String.class);
        assertStablePage(objectMapper.readTree(publicEvents.getBody()));

        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD).token();
        ResponseEntity<String> adminEvents = exchange(HttpMethod.GET, "/api/admin/events?page=0&size=10",
                null, adminToken, String.class);
        assertStablePage(objectMapper.readTree(adminEvents.getBody()));

        AuthResponse attendee = register("Page Attendee", uniqueEmail(), "Test-Password-123!");
        ResponseEntity<String> bookings = exchange(HttpMethod.GET, "/api/bookings/me?page=0&size=10",
                null, attendee.token(), String.class);
        assertStablePage(objectMapper.readTree(bookings.getBody()));
    }

    @Test
    void fractionalTicketAndSeatQuantitiesAreRejectedWithoutChangingInventory() throws Exception {
        AuthResponse attendee = register("Fractional Quantity Attendee", uniqueEmail(), "Test-Password-123!");
        String adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD).token();
        EventResponse event = exchange(HttpMethod.POST, "/api/events", eventPayload("Whole Numbers Only"),
                adminToken, EventResponse.class).getBody();
        assertThat(event).isNotNull();

        ResponseEntity<String> fractionalBooking = exchange(HttpMethod.POST,
                "/api/events/" + event.id() + "/book", Map.of("tickets", new BigDecimal("1.5")),
                attendee.token(), String.class);
        assertThat(fractionalBooking.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(objectMapper.readTree(fractionalBooking.getBody()).path("status").asInt()).isEqualTo(400);
        assertThat(objectMapper.readTree(fractionalBooking.getBody()).path("path").asText())
                .isEqualTo("/api/events/" + event.id() + "/book");
        assertThat(bookings.count()).isZero();
        assertThat(events.findById(event.id()).orElseThrow().getAvailableSeats()).isEqualTo(5);

        ResponseEntity<String> fractionalSeatAddition = exchange(HttpMethod.POST,
                "/api/events/" + event.id() + "/add-seats", Map.of("seats", new BigDecimal("2.5")),
                adminToken, String.class);
        assertThat(fractionalSeatAddition.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Event unchanged = events.findById(event.id()).orElseThrow();
        assertThat(unchanged.getTotalSeats()).isEqualTo(5);
        assertThat(unchanged.getAvailableSeats()).isEqualTo(5);
    }

    private void assertStablePage(com.fasterxml.jackson.databind.JsonNode page) {
        assertThat(page.has("content")).isTrue();
        assertThat(page.has("number")).isTrue();
        assertThat(page.has("size")).isTrue();
        assertThat(page.has("totalElements")).isTrue();
        assertThat(page.has("totalPages")).isTrue();
        assertThat(page.has("first")).isTrue();
        assertThat(page.has("last")).isTrue();
        assertThat(page.has("pageable")).isFalse();
    }

    private AuthResponse register(String name, String email, String password) {
        ResponseEntity<AuthResponse> response = exchange(HttpMethod.POST, "/api/auth/register",
                Map.of("fullName", name, "email", email, "password", password), null, AuthResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody();
    }

    private AuthResponse login(String email, String password) {
        return exchange(HttpMethod.POST, "/api/auth/login", Map.of("email", email, "password", password),
                null, AuthResponse.class).getBody();
    }

    private Map<String, Object> eventPayload(String name) {
        return eventPayload(name, 5);
    }

    private Map<String, Object> eventPayload(String name, int seats) {
        return Map.of("eventCode", "IT-" + UUID.randomUUID(), "name", name,
                "description", "MySQL integration test event", "venue", "Test Hall",
                "category", "Integration", "eventDate", LocalDateTime.now().plusDays(5).withNano(0).toString(),
                "ticketPrice", new BigDecimal("25.00"), "totalSeats", seats);
    }

    private <T> ResponseEntity<T> exchange(HttpMethod method, String path, Object body,
            String token, Class<T> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) headers.setBearerAuth(token);
        return http.exchange("http://localhost:" + port + path, method,
                new HttpEntity<>(body, headers), responseType);
    }

    private List<HttpResponse<String>> concurrentPosts(String path, Object body, String token, int count)
            throws Exception {
        String json = body == null ? "{}" : objectMapper.writeValueAsString(body);
        HttpClient client = HttpClient.newHttpClient();
        ExecutorService executor = Executors.newFixedThreadPool(count);
        try {
            List<Future<HttpResponse<String>>> futures = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + token)
                        .POST(HttpRequest.BodyPublishers.ofString(json)).build();
                futures.add(executor.submit(() -> client.send(request, HttpResponse.BodyHandlers.ofString())));
            }
            List<HttpResponse<String>> responses = new ArrayList<>();
            for (Future<HttpResponse<String>> future : futures) responses.add(future.get());
            return responses;
        } finally {
            executor.shutdownNow();
        }
    }

    private String uniqueEmail() {
        return "integration-" + UUID.randomUUID() + "@example.test";
    }
}
