package com.eventbooking.repository;
import com.eventbooking.entity.Booking;
import com.eventbooking.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface BookingRepository extends JpaRepository<Booking,Long> {
    Page<Booking> findByUserIdOrderByBookingDateDesc(Long userId,Pageable pageable);
    @EntityGraph(attributePaths = {"user", "event"}) Page<Booking> findAllByOrderByBookingDateDesc(Pageable pageable);
    boolean existsByEventId(Long eventId);
    long countByStatus(BookingStatus status);
    @Query("select coalesce(sum(b.tickets), 0) from Booking b where b.status=:status") long sumTicketsByStatus(@Param("status") BookingStatus status);
    @Query("select coalesce(sum(b.totalPrice), 0) from Booking b where b.status=:status") BigDecimal sumTotalPriceByStatus(@Param("status") BookingStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Booking b join fetch b.event where b.id=:id") Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}
