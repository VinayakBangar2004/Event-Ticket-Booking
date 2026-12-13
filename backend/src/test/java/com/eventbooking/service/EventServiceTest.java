package com.eventbooking.service;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.eventbooking.dto.request.EventRequest;
import com.eventbooking.entity.Event;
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
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
@ExtendWith(MockitoExtension.class) class EventServiceTest {
 @Mock EventRepository events;@Mock BookingRepository bookings;@InjectMocks EventService service;
 private Event event;private EventRequest request;
 @BeforeEach void setup(){event=new Event("LIVE-01","Jazz Night","An evening set","Hall A","Music",LocalDateTime.now().plusDays(10),new BigDecimal("42.50"),10,6,null);ReflectionTestUtils.setField(event,"id",8L);request=new EventRequest("LIVE-01","Jazz Night","An evening set","Hall A","Music",LocalDateTime.now().plusDays(20),new BigDecimal("50.00"),12,null);}
 @Test void searchCombinesFiltersAndMapsResponse(){Pageable pageable=PageRequest.of(0,12,Sort.by("eventDate"));when(events.searchUpcoming(any(),eq("jazz"),eq("Hall A"),eq("Music"),any(),any(),eq(new BigDecimal("10")),eq(new BigDecimal("100")),eq(pageable))).thenReturn(new PageImpl<>(java.util.List.of(event),pageable,1));
  var result=service.search(" jazz "," Hall A ","Music",null,null,new BigDecimal("10"),new BigDecimal("100"),pageable);
  assertThat(result.getContent()).hasSize(1);assertThat(result.getContent().getFirst().eventCode()).isEqualTo("LIVE-01");}
 @Test void searchRejectsInvertedDateRange(){assertThatThrownBy(()->service.search(null,null,null,LocalDateTime.now().plusDays(2),LocalDateTime.now().plusDays(1),null,null,Pageable.unpaged())).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);verifyNoInteractions(events);}
 @Test void searchRejectsInvertedPriceRange(){assertThatThrownBy(()->service.search(null,null,null,null,null,new BigDecimal("30"),new BigDecimal("20"),Pageable.unpaged())).isInstanceOf(BusinessException.class).hasMessageContaining("Minimum price");verifyNoInteractions(events);}
 @Test void createNormalizesCodeAndStartsWithFullInventory(){when(events.existsByEventCodeIgnoreCase("LIVE-01")).thenReturn(false);when(events.save(any())).thenAnswer(i->{Event saved=i.getArgument(0);ReflectionTestUtils.setField(saved,"id",9L);return saved;});
  var created=service.create(request);
  assertThat(created.eventCode()).isEqualTo("LIVE-01");assertThat(created.totalSeats()).isEqualTo(12);assertThat(created.availableSeats()).isEqualTo(12);}
 @Test void createRejectsDuplicateCode(){when(events.existsByEventCodeIgnoreCase("LIVE-01")).thenReturn(true);assertThatThrownBy(()->service.create(request)).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.CONFLICT);verify(events,never()).save(any());}
 @Test void updatePreservesBookedSeatsWhenIncreasingCapacity(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));when(events.existsByEventCodeIgnoreCaseAndIdNot("LIVE-01",8L)).thenReturn(false);
  var updated=service.update(8L,request);assertThat(updated.totalSeats()).isEqualTo(12);assertThat(updated.availableSeats()).isEqualTo(8);}
 @Test void updateRejectsCapacityBelowAlreadyBookedCount(){request=new EventRequest("LIVE-01","Jazz Night","An evening set","Hall A","Music",LocalDateTime.now().plusDays(20),new BigDecimal("50.00"),3,null);when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));when(events.existsByEventCodeIgnoreCaseAndIdNot("LIVE-01",8L)).thenReturn(false);
  assertThatThrownBy(()->service.update(8L,request)).isInstanceOf(BusinessException.class).hasMessageContaining("4");assertThat(event.getTotalSeats()).isEqualTo(10);assertThat(event.getAvailableSeats()).isEqualTo(6);}
 @Test void updateRejectsDuplicateCode(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));when(events.existsByEventCodeIgnoreCaseAndIdNot("LIVE-01",8L)).thenReturn(true);assertThatThrownBy(()->service.update(8L,request)).isInstanceOf(BusinessException.class).hasMessageContaining("already exists");}
 @Test void deleteProtectsBookingHistory(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));when(bookings.existsByEventId(8L)).thenReturn(true);assertThatThrownBy(()->service.delete(8L)).isInstanceOf(BusinessException.class).hasMessageContaining("booking history");verify(events,never()).delete(any(Event.class));}
 @Test void deleteRemovesOnlyAnUnbookedEvent(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));when(bookings.existsByEventId(8L)).thenReturn(false);service.delete(8L);verify(events).delete(event);}
 @Test void addSeatsIncreasesCapacityAndAvailableSeats(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));var result=service.addSeats(8L,4);assertThat(result.totalSeats()).isEqualTo(14);assertThat(result.availableSeats()).isEqualTo(10);}
 @Test void addSeatsRejectsCapacityOverflowWithoutChangingInventory(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.of(event));assertThatThrownBy(()->service.addSeats(8L,Integer.MAX_VALUE)).isInstanceOf(BusinessException.class).hasMessageContaining("supported limit");assertThat(event.getTotalSeats()).isEqualTo(10);assertThat(event.getAvailableSeats()).isEqualTo(6);}
 @Test void missingEventReturnsNotFound(){when(events.findByIdForUpdate(8L)).thenReturn(Optional.empty());assertThatThrownBy(()->service.addSeats(8L,2)).isInstanceOf(BusinessException.class).extracting(e->((BusinessException)e).getStatus()).isEqualTo(HttpStatus.NOT_FOUND);}
}
