package com.eventbooking.dto.request;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record EventRequest(@NotBlank @Size(max=40) String eventCode,@NotBlank @Size(max=180) String name,@NotBlank @Size(max=5000) String description,@NotBlank @Size(max=180) String venue,@NotBlank @Size(max=60) String category,@NotNull @Future LocalDateTime eventDate,@NotNull @DecimalMin(value="0.00",inclusive=false) @Digits(integer=8,fraction=2) BigDecimal ticketPrice,@Min(1) int totalSeats,@Size(max=1000) String imageUrl) {}
