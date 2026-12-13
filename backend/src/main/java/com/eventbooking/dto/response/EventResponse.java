package com.eventbooking.dto.response;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record EventResponse(Long id,String eventCode,String name,String description,String venue,String category,LocalDateTime eventDate,BigDecimal ticketPrice,int totalSeats,int availableSeats,String imageUrl) {}
