package com.example.warranty.persistence;

import com.example.warranty.domain.WarrantyClaim;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarrantyClaimRepository extends JpaRepository<WarrantyClaim, String> {
    long countBySerialNumberAndClaimDateBetween(String serialNumber, LocalDate start, LocalDate end);
}

