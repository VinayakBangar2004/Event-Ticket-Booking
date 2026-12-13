package com.eventbooking.dto.response;

import com.eventbooking.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminBookingResponse(
        Long id,
        String bookingReference,
        Long eventId,
        String eventName,
        String venue,
        LocalDateTime eventDate,
        String attendeeName,
        String attendeeEmail,
        int tickets,
        BigDecimal ticketPriceAtBooking,
        BigDecimal totalPrice,
        LocalDateTime bookingDate,
        BookingStatus status) {}
