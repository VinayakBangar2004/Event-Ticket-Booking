package com.eventbooking.dto.request;
import jakarta.validation.constraints.Min;
public record BookRequest(@Min(value=1,message="Tickets must be at least one") int tickets) {}
