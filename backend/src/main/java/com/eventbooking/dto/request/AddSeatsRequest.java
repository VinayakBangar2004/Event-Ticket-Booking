package com.eventbooking.dto.request;
import jakarta.validation.constraints.Min;
public record AddSeatsRequest(@Min(value=1,message="Seats must be a positive whole number") int seats) {}
