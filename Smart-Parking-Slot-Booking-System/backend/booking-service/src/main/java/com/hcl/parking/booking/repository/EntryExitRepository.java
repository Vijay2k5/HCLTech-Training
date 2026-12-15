package com.hcl.parking.booking.repository;

import com.hcl.parking.booking.entity.EntryExit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EntryExitRepository extends JpaRepository<EntryExit, Long> {
    Optional<EntryExit> findFirstByVehiclePlateIgnoreCaseAndExitTimeIsNull(String vehiclePlate);
    List<EntryExit> findByLotIdAndEntryTimeBetween(Long lotId, Instant from, Instant to);
}