package com.eventbooking.dto.response;

import java.math.BigDecimal;

public record AdminDashboardResponse(
        long totalEvents,
        long totalBookings,
        long confirmedBookings,
        long cancelledBookings,
        long ticketsSold,
        long availableTickets,
        BigDecimal confirmedRevenue) {}
