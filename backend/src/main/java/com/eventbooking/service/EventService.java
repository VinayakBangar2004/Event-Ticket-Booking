package com.eventbooking.service;
import com.eventbooking.dto.request.EventRequest;
import com.eventbooking.dto.response.EventResponse;
import com.eventbooking.entity.Event;
import com.eventbooking.exception.BusinessException;
import com.eventbooking.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class EventService {
 private final EventRepository events;private final BookingRepository bookings;
 public EventService(EventRepository events,BookingRepository bookings){this.events=events;this.bookings=bookings;}
 @Transactional(readOnly=true) public Page<EventResponse> search(String name,String venue,String category,LocalDateTime fromDate,LocalDateTime toDate,BigDecimal minPrice,BigDecimal maxPrice,Pageable pageable){if(fromDate!=null&&toDate!=null&&fromDate.isAfter(toDate))throw new BusinessException(HttpStatus.BAD_REQUEST,"Start date must be before end date");if(minPrice!=null&&maxPrice!=null&&minPrice.compareTo(maxPrice)>0)throw new BusinessException(HttpStatus.BAD_REQUEST,"Minimum price cannot exceed maximum price");return events.searchUpcoming(LocalDateTime.now(),blank(name),blank(venue),blank(category),fromDate,toDate,minPrice,maxPrice,pageable).map(this::map);}
 @Transactional public EventResponse create(EventRequest r){if(events.existsByEventCodeIgnoreCase(r.eventCode().trim()))throw new BusinessException(HttpStatus.CONFLICT,"Event code already exists");Event e=new Event(r.eventCode().trim().toUpperCase(),r.name().trim(),r.description().trim(),r.venue().trim(),r.category().trim(),r.eventDate(),r.ticketPrice(),r.totalSeats(),r.totalSeats(),blank(r.imageUrl()));return map(events.save(e));}
 @Transactional public EventResponse update(Long id,EventRequest r){Event e=events.findByIdForUpdate(id).orElseThrow(()->notFound("Event not found"));if(events.existsByEventCodeIgnoreCaseAndIdNot(r.eventCode().trim(),id))throw new BusinessException(HttpStatus.CONFLICT,"Event code already exists");int booked=e.getTotalSeats()-e.getAvailableSeats();if(r.totalSeats()<booked)throw new BusinessException(HttpStatus.CONFLICT,"Total seats cannot be less than the number of booked tickets ("+booked+")");e.update(r.eventCode().trim().toUpperCase(),r.name().trim(),r.description().trim(),r.venue().trim(),r.category().trim(),r.eventDate(),r.ticketPrice(),r.totalSeats(),blank(r.imageUrl()));return map(e);}
 @Transactional public void delete(Long id){Event e=events.findByIdForUpdate(id).orElseThrow(()->notFound("Event not found"));if(bookings.existsByEventId(id))throw new BusinessException(HttpStatus.CONFLICT,"Events with booking history cannot be deleted");events.delete(e);}
 @Transactional public EventResponse addSeats(Long id,int seats){if(seats<1)throw new BusinessException(HttpStatus.BAD_REQUEST,"Seats must be a positive whole number");Event e=events.findByIdForUpdate(id).orElseThrow(()->notFound("Event not found"));if((long)e.getTotalSeats()+seats>Integer.MAX_VALUE)throw new BusinessException(HttpStatus.BAD_REQUEST,"The requested capacity exceeds the supported limit");e.addSeats(seats);return map(e);}
 @Transactional(readOnly=true) public Event getForBooking(Long id){return events.findById(id).orElseThrow(()->notFound("Event not found"));}
 @Transactional(readOnly=true) public EventResponse get(Long id){return map(events.findById(id).orElseThrow(()->notFound("Event not found")));}
 public EventResponse map(Event e){return new EventResponse(e.getId(),e.getEventCode(),e.getName(),e.getDescription(),e.getVenue(),e.getCategory(),e.getEventDate(),e.getTicketPrice(),e.getTotalSeats(),e.getAvailableSeats(),e.getImageUrl());}
 private String blank(String s){return s==null||s.isBlank()?null:s.trim();}
 private BusinessException notFound(String message){return new BusinessException(HttpStatus.NOT_FOUND,message);}
}
