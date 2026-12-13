package com.eventbooking.dto.response;
import com.eventbooking.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record BookingResponse(Long id,String bookingReference,Long eventId,String eventName,String venue,LocalDateTime eventDate,int tickets,BigDecimal ticketPriceAtBooking,BigDecimal totalPrice,LocalDateTime bookingDate,BookingStatus status) {}
