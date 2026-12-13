package com.eventbooking.controller;

import com.eventbooking.dto.response.AdminBookingResponse;
import com.eventbooking.dto.response.AdminDashboardResponse;
import com.eventbooking.dto.response.EventResponse;
import com.eventbooking.dto.response.PageResponse;
import com.eventbooking.exception.ApiError;
import com.eventbooking.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {
    private final AdminDashboardService service;

    public AdminController(AdminDashboardService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get event, ticket, and booking statistics (ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Administrator dashboard statistics"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public AdminDashboardResponse dashboard() {
        return service.dashboard();
    }

    @GetMapping("/events")
    @Operation(summary = "List all events for the administrator event table (ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paged event management list"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<EventResponse> events(
            @PageableDefault(size = 20, sort = "eventDate", direction = Sort.Direction.ASC)
                    Pageable pageable) {
        return PageResponse.from(service.events(pageable));
    }

    @GetMapping("/bookings")
    @Operation(summary = "List bookings with attendee details (ADMIN)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paged booking details including attendee information"),
        @ApiResponse(responseCode = "401", description = "Authentication is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "An administrator role is required",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<AdminBookingResponse> bookings(
            @PageableDefault(size = 20, sort = "bookingDate", direction = Sort.Direction.DESC)
                    Pageable pageable) {
        return PageResponse.from(service.bookings(pageable));
    }
}
