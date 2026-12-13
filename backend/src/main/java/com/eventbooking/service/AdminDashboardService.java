package com.eventbooking.service;

import com.eventbooking.dto.response.AdminBookingResponse;
import com.eventbooking.dto.response.AdminDashboardResponse;
import com.eventbooking.dto.response.EventResponse;
import com.eventbooking.entity.Booking;
import com.eventbooking.enums.BookingStatus;
import com.eventbooking.repository.BookingRepository;
import com.eventbooking.repository.EventRepository;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminDashboardService {
    private final EventRepository events;
    private final BookingRepository bookings;

    public AdminDashboardService(EventRepository events, BookingRepository bookings) {
        this.events = events;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        long confirmed = bookings.countByStatus(BookingStatus.CONFIRMED);
        long cancelled = bookings.countByStatus(BookingStatus.CANCELLED);
        BigDecimal revenue = bookings.sumTotalPriceByStatus(BookingStatus.CONFIRMED);
        return new AdminDashboardResponse(
                events.count(),
                bookings.count(),
                confirmed,
                cancelled,
                bookings.sumTicketsByStatus(BookingStatus.CONFIRMED),
                events.sumAvailableSeats(),
                revenue == null ? BigDecimal.ZERO : revenue);
    }

    @Transactional(readOnly = true)
    public Page<AdminBookingResponse> bookings(Pageable pageable) {
        return bookings.findAllByOrderByBookingDateDesc(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> events(Pageable pageable) {
        return events.findAllByOrderByEventDateAsc(pageable).map(event -> new EventResponse(
                event.getId(),
                event.getEventCode(),
                event.getName(),
                event.getDescription(),
                event.getVenue(),
                event.getCategory(),
                event.getEventDate(),
                event.getTicketPrice(),
                event.getTotalSeats(),
                event.getAvailableSeats(),
                event.getImageUrl()));
    }

    private AdminBookingResponse toResponse(Booking booking) {
        var event = booking.getEvent();
        var attendee = booking.getUser();
        return new AdminBookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getEventDate(),
                attendee.getFullName(),
                attendee.getEmail(),
                booking.getTickets(),
                booking.getTicketPriceAtBooking(),
                booking.getTotalPrice(),
                booking.getBookingDate(),
                booking.getStatus());
    }
}
