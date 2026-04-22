package com.example.warranty.service;

import com.example.warranty.domain.PartCategory;
import com.example.warranty.domain.WarrantyClaim;
import com.example.warranty.persistence.WarrantyClaimRepository;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarrantyService {

    private final WarrantyClaimRepository warrantyClaimRepository;

    public WarrantyService(WarrantyClaimRepository warrantyClaimRepository) {
        this.warrantyClaimRepository = warrantyClaimRepository;
    }

    public record ValidationResult(
            boolean eligible,
            boolean highRisk,
            ValidationStatus status,
            double riskScore
    ) {}

    public ValidationResult validateClaim(
            String serialNumber,
            PartCategory partCategory,
            LocalDate purchaseDate,
            LocalDate claimDate
    ) {
        Objects.requireNonNull(serialNumber, "serialNumber");
        Objects.requireNonNull(partCategory, "partCategory");
        Objects.requireNonNull(purchaseDate, "purchaseDate");
        Objects.requireNonNull(claimDate, "claimDate");

        // Rule 1: Reject if purchaseDate is > 24 months from claimDate (i.e., older than 24 months)
        var age = Period.between(purchaseDate, claimDate);
        if (age.isNegative()) {
            return new ValidationResult(false, true, ValidationStatus.REJECTED, 1.0);
        }
        if (age.toTotalMonths() > 24) {
            return new ValidationResult(false, true, ValidationStatus.REJECTED, 1.0);
        }

        // Rule 2: High risk if this serial number has had > 3 claims in last 6 months.
        // For a *new* claim, "had > 3 claims" means there are already >= 3 claims in the window,
        // so this submission would exceed 3.
        LocalDate windowStart = claimDate.minusMonths(6);
        long priorClaims = warrantyClaimRepository.countBySerialNumberAndClaimDateBetween(serialNumber, windowStart, claimDate);
        boolean highRisk = priorClaims >= 3;

        double riskScore = highRisk ? 0.9 : 0.3;
        ValidationStatus status = highRisk ? ValidationStatus.HIGH_RISK : ValidationStatus.ELIGIBLE;
        return new ValidationResult(true, highRisk, status, riskScore);
    }

    @Transactional
    public WarrantyClaim submitClaim(
            String serialNumber,
            PartCategory partCategory,
            LocalDate purchaseDate,
            LocalDate claimDate
    ) {
        ValidationResult result = validateClaim(serialNumber, partCategory, purchaseDate, claimDate);
        if (!result.eligible()) {
            throw new IllegalArgumentException("Claim rejected by warranty rules");
        }

        WarrantyClaim claim = new WarrantyClaim(
                UUID.randomUUID().toString(),
                serialNumber,
                partCategory,
                purchaseDate,
                claimDate,
                result.riskScore()
        );
        return warrantyClaimRepository.save(claim);
    }
}

