package com.hcl.parking.booking.repository;

import com.hcl.parking.booking.entity.MonthlyPass;
import com.hcl.parking.booking.entity.PassStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MonthlyPassRepository extends JpaRepository<MonthlyPass, Long> {
    Optional<MonthlyPass> findFirstByLotIdAndVehiclePlateIgnoreCaseAndStatusAndValidUntilAfter(
            Long lotId, String vehiclePlate, PassStatus status, Instant now);

    List<MonthlyPass> findByDriverIdOrderByValidUntilDesc(Long driverId);
}