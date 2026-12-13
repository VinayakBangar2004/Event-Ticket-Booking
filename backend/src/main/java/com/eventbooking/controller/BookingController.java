package com.eventbooking.controller;

import com.eventbooking.dto.response.BookingResponse;
import com.eventbooking.dto.response.PageResponse;
import com.eventbooking.exception.ApiError;
import com.eventbooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @Operation(summary = "List the authenticated user's bookings",
            description = "Supports page, size, and sort parameters; returns only the caller's bookings.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paged booking history"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<BookingResponse> mine(
            @PageableDefault(size = 10, sort = "bookingDate", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication auth) {
        return PageResponse.from(service.mine(auth.getName(), pageable));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an owned booking before its event starts")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Booking cancelled"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "Only the booking owner may cancel it",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "Booking was not found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Booking is already cancelled or event has started",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        return service.cancel(id, auth.getName());
    }
}
