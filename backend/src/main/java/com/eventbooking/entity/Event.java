package com.eventbooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="events", indexes={@Index(name="idx_events_date", columnList="event_date"), @Index(name="idx_events_category", columnList="category"), @Index(name="idx_events_venue", columnList="venue")})
public class Event {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="event_code", nullable=false, unique=true, length=40) private String eventCode;
    @Column(nullable=false, length=180) private String name;
    @Column(nullable=false, columnDefinition="TEXT") private String description;
    @Column(nullable=false, length=180) private String venue;
    @Column(nullable=false, length=60) private String category;
    @Column(name="event_date", nullable=false) private LocalDateTime eventDate;
    @Column(name="ticket_price", nullable=false, precision=10, scale=2) private BigDecimal ticketPrice;
    @Column(name="total_seats", nullable=false) private int totalSeats;
    @Column(name="available_seats", nullable=false) private int availableSeats;
    @Column(name="image_url", length=1000) private String imageUrl;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    protected Event() {}
    public Event(String eventCode,String name,String description,String venue,String category,LocalDateTime eventDate,BigDecimal ticketPrice,int totalSeats,int availableSeats,String imageUrl) { this.eventCode=eventCode;this.name=name;this.description=description;this.venue=venue;this.category=category;this.eventDate=eventDate;this.ticketPrice=ticketPrice;this.totalSeats=totalSeats;this.availableSeats=availableSeats;this.imageUrl=imageUrl; }
    @PrePersist void created(){createdAt=LocalDateTime.now();updatedAt=createdAt;} @PreUpdate void updated(){updatedAt=LocalDateTime.now();}
    public Long getId(){return id;} public String getEventCode(){return eventCode;} public String getName(){return name;} public String getDescription(){return description;} public String getVenue(){return venue;} public String getCategory(){return category;} public LocalDateTime getEventDate(){return eventDate;} public BigDecimal getTicketPrice(){return ticketPrice;} public int getTotalSeats(){return totalSeats;} public int getAvailableSeats(){return availableSeats;} public String getImageUrl(){return imageUrl;}
    public void update(String eventCode,String name,String description,String venue,String category,LocalDateTime eventDate,BigDecimal ticketPrice,int totalSeats,String imageUrl){int booked=this.totalSeats-this.availableSeats;this.eventCode=eventCode;this.name=name;this.description=description;this.venue=venue;this.category=category;this.eventDate=eventDate;this.ticketPrice=ticketPrice;this.totalSeats=totalSeats;this.availableSeats=totalSeats-booked;this.imageUrl=imageUrl;}
    public void setAvailableSeats(int seats){this.availableSeats=seats;} public void addSeats(int seats){this.totalSeats+=seats;this.availableSeats+=seats;}
}
