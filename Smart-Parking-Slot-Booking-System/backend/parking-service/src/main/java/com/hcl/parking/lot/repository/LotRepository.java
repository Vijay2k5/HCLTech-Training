package com.hcl.parking.lot.repository;

import com.hcl.parking.lot.entity.Lot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotRepository extends JpaRepository<Lot, Long> {
    Page<Lot> findByActiveTrue(Pageable pageable);
    Page<Lot> findByCityIgnoreCaseAndActiveTrue(String city, Pageable pageable);
}