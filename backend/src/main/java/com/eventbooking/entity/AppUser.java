package com.eventbooking.entity;

import com.eventbooking.enums.UserRole;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="full_name", nullable=false, length=120) private String fullName;
    @Column(nullable=false, unique=true, length=254) private String email;
    @Column(nullable=false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private UserRole role;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    protected AppUser() {}
    public AppUser(String fullName, String email, String password, UserRole role) { this.fullName=fullName; this.email=email; this.password=password; this.role=role; }
    @PrePersist void created() { createdAt=LocalDateTime.now(); updatedAt=createdAt; }
    @PreUpdate void updated() { updatedAt=LocalDateTime.now(); }
    public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPassword(){return password;} public UserRole getRole(){return role;} public LocalDateTime getCreatedAt(){return createdAt;}
    public void setRole(UserRole role){this.role=role;}
}
