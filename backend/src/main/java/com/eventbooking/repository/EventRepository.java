package com.eventbooking.repository;
import com.eventbooking.entity.Event;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface EventRepository extends JpaRepository<Event,Long> {
    boolean existsByEventCodeIgnoreCase(String eventCode);
    boolean existsByEventCodeIgnoreCaseAndIdNot(String eventCode,Long id);
    Page<Event> findAllByOrderByEventDateAsc(Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from Event e where e.id=:id") Optional<Event> findByIdForUpdate(@Param("id") Long id);
    @Query("select coalesce(sum(e.availableSeats), 0) from Event e") long sumAvailableSeats();
    @Query("select e from Event e where e.eventDate >= :now and (:name is null or lower(e.name) like lower(concat('%',:name,'%'))) and (:venue is null or lower(e.venue) like lower(concat('%',:venue,'%'))) and (:category is null or lower(e.category)=lower(:category)) and (:fromDate is null or e.eventDate >= :fromDate) and (:toDate is null or e.eventDate <= :toDate) and (:minPrice is null or e.ticketPrice >= :minPrice) and (:maxPrice is null or e.ticketPrice <= :maxPrice)")
    Page<Event> searchUpcoming(@Param("now") LocalDateTime now,@Param("name") String name,@Param("venue") String venue,@Param("category") String category,@Param("fromDate") LocalDateTime fromDate,@Param("toDate") LocalDateTime toDate,@Param("minPrice") java.math.BigDecimal minPrice,@Param("maxPrice") java.math.BigDecimal maxPrice,Pageable pageable);
}
