package com.eventbooking.dto.response;
public record AuthResponse(String token,String tokenType,UserResponse user) {}
