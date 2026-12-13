package com.eventbooking.dto.response;
import com.eventbooking.enums.UserRole;
public record UserResponse(Long id,String fullName,String email,UserRole role) {}
