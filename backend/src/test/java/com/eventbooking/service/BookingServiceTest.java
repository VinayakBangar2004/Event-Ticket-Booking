package com.eventbooking.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.eventbooking.entity.*;
import com.eventbooking.enums.UserRole;
import com.eventbooking.exception.BusinessException;
import com.eventbooking.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class) class BookingServiceTest {
 @Mock EventRepository events;@Mock BookingRepository bookings;@Mock UserRepository users;@InjectMocks BookingService service;
 private AppUser user;private Event event;
 @BeforeEach void setup(){user=new AppUser("Rae User","rae@example.com","hash",UserRole.USER);ReflectionTestUtils.setField(user,"id",1L);event=new Event("LIVE-01","Jazz Night","An evening set","Hall A","Music",LocalDateTime.now().plusDays(10),new BigDecimal("42.50"),5,5,null);ReflectionTestUtils.setField(event,"id",9L);}
 @Test void booksTicketsAtCurrentPriceAndReducesInventory(){when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(events.findByIdForUpdate(9L)).thenReturn(Optional.of(event));when(bookings.save(any())).thenAnswer(i->i.getArgument(0));
  var result=service.book(9L,2,"rae@example.com");
  assertThat(result.totalPrice()).isEqualByComparingTo("85.00");assertThat(result.ticketPriceAtBooking()).isEqualByComparingTo("42.50");assertThat(event.getAvailableSeats()).isEqualTo(3);verify(bookings).save(any(Booking.class));}
 @Test void rejectedOversellLeavesInventoryAndBookingRecordsUnchanged(){event.setAvailableSeats(1);when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(events.findByIdForUpdate(9L)).thenReturn(Optional.of(event));
  assertThatThrownBy(()->service.book(9L,2,"rae@example.com")).isInstanceOf(BusinessException.class).hasMessageContaining("Only 1 tickets");
  assertThat(event.getAvailableSeats()).isEqualTo(1);verify(bookings,never()).save(any());}
 @Test void rejectsZeroTicketQuantity(){assertThatThrownBy(()->service.book(9L,0,"rae@example.com")).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);verifyNoInteractions(events,bookings,users);}
 @Test void rejectsEventThatHasAlreadyStarted(){event=new Event("OLD","Old","description","Hall","Music",LocalDateTime.now().minusMinutes(1),BigDecimal.TEN,3,3,null);when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(events.findByIdForUpdate(9L)).thenReturn(Optional.of(event));
  assertThatThrownBy(()->service.book(9L,1,"rae@example.com")).isInstanceOf(BusinessException.class).hasMessageContaining("already started");assertThat(event.getAvailableSeats()).isEqualTo(3);verify(bookings,never()).save(any());}
 @Test void cancellationRestoresSeatsOnceAndSecondAttemptIsRejected(){event.setAvailableSeats(3);Booking booking=new Booking("EB-123",user,event,2,new BigDecimal("42.50"),new BigDecimal("85.00"));when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(bookings.findByIdForUpdate(21L)).thenReturn(Optional.of(booking));when(events.findByIdForUpdate(9L)).thenReturn(Optional.of(event));
  var cancelled=service.cancel(21L,"rae@example.com");assertThat(cancelled.status().name()).isEqualTo("CANCELLED");assertThat(event.getAvailableSeats()).isEqualTo(5);
  assertThatThrownBy(()->service.cancel(21L,"rae@example.com")).isInstanceOf(BusinessException.class).hasMessageContaining("already been cancelled");assertThat(event.getAvailableSeats()).isEqualTo(5);verify(events,times(1)).findByIdForUpdate(9L);}
 @Test void bookingOwnerCannotBeImpersonatedForCancellation(){AppUser other=new AppUser("Other User","other@example.com","hash",UserRole.USER);ReflectionTestUtils.setField(other,"id",2L);Booking booking=new Booking("EB-456",user,event,1,new BigDecimal("42.50"),new BigDecimal("42.50"));when(users.findByEmailIgnoreCase("other@example.com")).thenReturn(Optional.of(other));when(bookings.findByIdForUpdate(21L)).thenReturn(Optional.of(booking));
  assertThatThrownBy(()->service.cancel(21L,"other@example.com")).isInstanceOf(BusinessException.class).extracting(ex->((BusinessException)ex).getStatus()).isEqualTo(HttpStatus.FORBIDDEN);assertThat(event.getAvailableSeats()).isEqualTo(5);verifyNoInteractions(events);}
 @Test void cancellationAfterEventStartDoesNotRestoreInventory(){event=new Event("PAST","Past show","description","Hall","Music",LocalDateTime.now().minusMinutes(1),BigDecimal.TEN,5,3,null);ReflectionTestUtils.setField(event,"id",9L);Booking booking=new Booking("EB-789",user,event,2,BigDecimal.TEN,new BigDecimal("20.00"));when(users.findByEmailIgnoreCase("rae@example.com")).thenReturn(Optional.of(user));when(bookings.findByIdForUpdate(21L)).thenReturn(Optional.of(booking));when(events.findByIdForUpdate(9L)).thenReturn(Optional.of(event));
  assertThatThrownBy(()->service.cancel(21L,"rae@example.com")).isInstanceOf(BusinessException.class).hasMessageContaining("after the event starts");assertThat(event.getAvailableSeats()).isEqualTo(3);assertThat(booking.getStatus().name()).isEqualTo("CONFIRMED");}
}
