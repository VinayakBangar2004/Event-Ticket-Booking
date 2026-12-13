package com.eventbooking.service;
import com.eventbooking.dto.response.BookingResponse;
import com.eventbooking.entity.*;
import com.eventbooking.enums.BookingStatus;
import com.eventbooking.exception.BusinessException;
import com.eventbooking.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class BookingService {
 private final EventRepository events;private final BookingRepository bookings;private final UserRepository users;
 public BookingService(EventRepository events,BookingRepository bookings,UserRepository users){this.events=events;this.bookings=bookings;this.users=users;}
 @Transactional public BookingResponse book(Long eventId,int tickets,String email){if(tickets<1)throw new BusinessException(HttpStatus.BAD_REQUEST,"Tickets must be at least one");AppUser user=user(email);Event event=events.findByIdForUpdate(eventId).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Event not found"));if(!event.getEventDate().isAfter(LocalDateTime.now()))throw new BusinessException(HttpStatus.CONFLICT,"This event has already started");if(tickets>event.getAvailableSeats())throw new BusinessException(HttpStatus.CONFLICT,"Only "+event.getAvailableSeats()+" tickets are available");BigDecimal unit=event.getTicketPrice(),total=unit.multiply(BigDecimal.valueOf(tickets));event.setAvailableSeats(event.getAvailableSeats()-tickets);Booking saved=bookings.save(new Booking("EB-"+UUID.randomUUID().toString().substring(0,12).toUpperCase(),user,event,tickets,unit,total));return map(saved);}
 @Transactional(readOnly=true) public Page<BookingResponse> mine(String email,Pageable pageable){AppUser user=user(email);return bookings.findByUserIdOrderByBookingDateDesc(user.getId(),pageable).map(this::map);}
 @Transactional public BookingResponse cancel(Long id,String email){AppUser user=user(email);Booking booking=bookings.findByIdForUpdate(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Booking not found"));if(!booking.getUser().getId().equals(user.getId()))throw new BusinessException(HttpStatus.FORBIDDEN,"You cannot cancel another user's booking");if(booking.getStatus()==BookingStatus.CANCELLED)throw new BusinessException(HttpStatus.CONFLICT,"This booking has already been cancelled");Event event=events.findByIdForUpdate(booking.getEvent().getId()).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Event not found"));if(!event.getEventDate().isAfter(LocalDateTime.now()))throw new BusinessException(HttpStatus.CONFLICT,"Bookings cannot be cancelled after the event starts");booking.cancel();event.setAvailableSeats(event.getAvailableSeats()+booking.getTickets());return map(booking);}
 private AppUser user(String email){return users.findByEmailIgnoreCase(email).orElseThrow(()->new BusinessException(HttpStatus.UNAUTHORIZED,"Authenticated user no longer exists"));}
 private BookingResponse map(Booking b){Event e=b.getEvent();return new BookingResponse(b.getId(),b.getBookingReference(),e.getId(),e.getName(),e.getVenue(),e.getEventDate(),b.getTickets(),b.getTicketPriceAtBooking(),b.getTotalPrice(),b.getBookingDate(),b.getStatus());}
}
