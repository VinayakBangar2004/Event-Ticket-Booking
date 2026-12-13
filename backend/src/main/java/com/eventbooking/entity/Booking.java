package com.eventbooking.entity;

import com.eventbooking.enums.BookingStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="bookings", indexes={@Index(name="idx_bookings_user_date",columnList="user_id, booking_date"),@Index(name="idx_bookings_event",columnList="event_id")})
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="booking_reference",nullable=false,unique=true,length=40) private String bookingReference;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="event_id",nullable=false) private Event event;
    @Column(nullable=false) private int tickets;
    @Column(name="ticket_price_at_booking",nullable=false,precision=10,scale=2) private BigDecimal ticketPriceAtBooking;
    @Column(name="total_price",nullable=false,precision=12,scale=2) private BigDecimal totalPrice;
    @Column(name="booking_date",nullable=false) private LocalDateTime bookingDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private BookingStatus status;
    protected Booking() {}
    public Booking(String reference,AppUser user,Event event,int tickets,BigDecimal price,BigDecimal total){this.bookingReference=reference;this.user=user;this.event=event;this.tickets=tickets;this.ticketPriceAtBooking=price;this.totalPrice=total;this.bookingDate=LocalDateTime.now();this.status=BookingStatus.CONFIRMED;}
    public Long getId(){return id;} public String getBookingReference(){return bookingReference;} public AppUser getUser(){return user;} public Event getEvent(){return event;} public int getTickets(){return tickets;} public BigDecimal getTicketPriceAtBooking(){return ticketPriceAtBooking;} public BigDecimal getTotalPrice(){return totalPrice;} public LocalDateTime getBookingDate(){return bookingDate;} public BookingStatus getStatus(){return status;} public void cancel(){status=BookingStatus.CANCELLED;}
}
