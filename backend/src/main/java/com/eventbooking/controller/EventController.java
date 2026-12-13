package com.eventbooking.controller;

import com.eventbooking.dto.request.AddSeatsRequest;
import com.eventbooking.dto.request.BookRequest;
import com.eventbooking.dto.request.EventRequest;
import com.eventbooking.dto.response.BookingResponse;
import com.eventbooking.dto.response.EventResponse;
import com.eventbooking.dto.response.PageResponse;
import com.eventbooking.exception.ApiError;
import com.eventbooking.service.BookingService;
import com.eventbooking.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;
    private final BookingService bookings;

    public EventController(EventService service, BookingService bookings) {
        this.service = service;
        this.bookings = bookings;
    }

    @GetMapping({"", "/", "/search"})
    @Operation(summary = "List and search upcoming events",
            description = "Combine name, venue, category, date, and price filters. Dates use ISO local date-time. "
                    + "Supports page, size (maximum 100), and sort parameters.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paged upcoming events"),
        @ApiResponse(responseCode = "400", description = "Invalid filter or pagination value",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EventResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String venue,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 12, sort = "eventDate", direction = Sort.Direction.ASC) Pageable pageable) {
        return PageResponse.from(service.search(name, venue, category, fromDate, toDate, minPrice, maxPrice, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event details")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event details"),
        @ApiResponse(responseCode = "404", description = "Event was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public EventResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create event (ADMIN)", description = "The event date must be in the future.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event created"),
        @ApiResponse(responseCode = "400", description = "Event fields are invalid",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Event code already exists",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = EventRequest.class),
                    examples = @ExampleObject(name = "Valid event",
                            value = "{\"eventCode\":\"FRIDAY-JAZZ\",\"name\":\"Friday Night Jazz\","
                                    + "\"description\":\"A live set in an intimate room.\",\"venue\":\"Blue Room\","
                                    + "\"category\":\"Music\",\"eventDate\":\"2027-05-14T20:00:00\","
                                    + "\"ticketPrice\":42.50,\"totalSeats\":120,\"imageUrl\":null}")))
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update event (ADMIN)", description = "Cannot reduce capacity below booked tickets.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event updated"),
        @ApiResponse(responseCode = "400", description = "Event fields are invalid",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "Event was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Event code or capacity conflicts with bookings",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete event without booking history (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event deleted"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "Event was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Event with booking history cannot be deleted",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/add-seats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add event seats (ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Seat capacity increased"),
        @ApiResponse(responseCode = "400", description = "Seat count must be a positive integer",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "Event was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = AddSeatsRequest.class),
                    examples = @ExampleObject(name = "Add seats", value = "{\"seats\":25}")))
    public EventResponse addSeats(@PathVariable Long id, @Valid @RequestBody AddSeatsRequest request) {
        return service.addSeats(id, request.seats());
    }

    @PostMapping("/{id}/book")
    @Operation(summary = "Book tickets (authenticated user)",
            description = "Booking is transactional and fails with 409 when inventory is insufficient.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Booking confirmed",
                content = @Content(schema = @Schema(implementation = BookingResponse.class),
                        examples = @ExampleObject(name = "Booking confirmation",
                                value = "{\"id\":42,\"bookingReference\":\"BK-8F32A1\",\"eventId\":7,"
                                        + "\"eventName\":\"Friday Night Jazz\",\"venue\":\"Blue Room\","
                                        + "\"eventDate\":\"2027-05-14T20:00:00\",\"tickets\":2,"
                                        + "\"ticketPriceAtBooking\":42.50,\"totalPrice\":85.00,"
                                        + "\"bookingDate\":\"2027-04-01T10:00:00\",\"status\":\"CONFIRMED\"}"))),
        @ApiResponse(responseCode = "400", description = "Ticket quantity is invalid",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(name = "Invalid ticket quantity",
                                value = "{\"timestamp\":\"2026-12-12T12:00:00Z\",\"status\":400,"
                                        + "\"error\":\"Bad Request\",\"message\":\"tickets: Tickets must be at least one\","
                                        + "\"path\":\"/api/events/7/book\"}"))),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "Event was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Event has started or inventory is insufficient",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class),
                        examples = @ExampleObject(name = "Insufficient seats",
                                value = "{\"timestamp\":\"2026-12-12T12:00:00Z\",\"status\":409,"
                                        + "\"error\":\"Conflict\",\"message\":\"Only 1 tickets are available\","
                                        + "\"path\":\"/api/events/7/book\"}")))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = BookRequest.class),
                    examples = @ExampleObject(name = "Two tickets", value = "{\"tickets\":2}")))
    public BookingResponse book(@PathVariable Long id, @Valid @RequestBody BookRequest request,
            Authentication authentication) {
        return bookings.book(id, request.tickets(), authentication.getName());
    }
}
