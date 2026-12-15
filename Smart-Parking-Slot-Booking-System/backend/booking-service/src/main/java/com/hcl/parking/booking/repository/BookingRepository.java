package com.hcl.parking.booking.repository;

import com.hcl.parking.booking.entity.Booking;
import com.hcl.parking.booking.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT b FROM Booking b
           WHERE b.slotId = :slotId
             AND b.status IN :activeStatuses
             AND b.startTime < :endTime
             AND b.endTime > :startTime
           """)
    List<Booking> findOverlappingBookingsForUpdate(
            @Param("slotId") Long slotId,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );

    Optional<Booking> findByBookingRef(String bookingRef);

    Page<Booking> findByDriverIdOrderByStartTimeDesc(Long driverId, Pageable pageable);
}