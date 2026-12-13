package com.eventbooking.service;
import static org.assertj.core.api.Assertions.assertThat;
import com.eventbooking.entity.Event;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
class EventSeatInvariantTest {
 @Test void changingCapacityPreservesNumberOfBookedSeats(){Event event=new Event("A","Name","Description","Venue","Music",LocalDateTime.now().plusDays(2),BigDecimal.TEN,10,6,null);
  event.update("A","Name","Description","Venue","Music",LocalDateTime.now().plusDays(2),BigDecimal.TEN,12,null);
  assertThat(event.getAvailableSeats()).isEqualTo(8);assertThat(event.getTotalSeats()-event.getAvailableSeats()).isEqualTo(4);}
}
