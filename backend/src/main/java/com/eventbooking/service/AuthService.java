package com.eventbooking.service;
import com.eventbooking.dto.request.*;
import com.eventbooking.dto.response.*;
import com.eventbooking.entity.AppUser;
import com.eventbooking.enums.UserRole;
import com.eventbooking.exception.BusinessException;
import com.eventbooking.repository.UserRepository;
import com.eventbooking.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class AuthService {
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 @Transactional public AuthResponse register(RegisterRequest request){String email=request.email().trim().toLowerCase();if(users.existsByEmailIgnoreCase(email))throw new BusinessException(HttpStatus.CONFLICT,"An account with this email already exists");AppUser user=users.save(new AppUser(request.fullName().trim(),email,encoder.encode(request.password()),UserRole.USER));return response(user);}
 @Transactional(readOnly=true) public AuthResponse login(LoginRequest request){AppUser user=users.findByEmailIgnoreCase(request.email().trim()).filter(u->encoder.matches(request.password(),u.getPassword())).orElseThrow(()->new BusinessException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect"));return response(user);}
 private AuthResponse response(AppUser u){return new AuthResponse(jwt.generate(u),"Bearer",new UserResponse(u.getId(),u.getFullName(),u.getEmail(),u.getRole()));}
}
