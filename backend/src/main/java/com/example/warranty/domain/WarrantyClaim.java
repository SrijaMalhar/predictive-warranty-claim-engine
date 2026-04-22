package com.example.warranty.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "warranty_claims")
public class WarrantyClaim {

    @Id
    @Column(name = "claim_id", nullable = false, updatable = false, length = 36)
    private String claimId;

    @Column(name = "serial_number", nullable = false, length = 64)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "part_category", nullable = false, length = 32)
    private PartCategory partCategory;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate;

    @Column(name = "risk_score", nullable = false)
    private double riskScore;

    protected WarrantyClaim() {}

    public WarrantyClaim(
            String claimId,
            String serialNumber,
            PartCategory partCategory,
            LocalDate purchaseDate,
            LocalDate claimDate,
            double riskScore
    ) {
        this.claimId = claimId;
        this.serialNumber = serialNumber;
        this.partCategory = partCategory;
        this.purchaseDate = purchaseDate;
        this.claimDate = claimDate;
        this.riskScore = riskScore;
    }

    public String getClaimId() {
        return claimId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public PartCategory getPartCategory() {
        return partCategory;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(double riskScore) {
        this.riskScore = riskScore;
    }
}

