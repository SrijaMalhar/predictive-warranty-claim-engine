package com.example.warranty.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.warranty.domain.PartCategory;
import com.example.warranty.persistence.WarrantyClaimRepository;
import com.example.warranty.service.ValidationStatus;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WarrantyServiceTest {

    @Mock
    WarrantyClaimRepository repository;

    @Test
    @SuppressWarnings("unused") // invoked by JUnit
    void validateClaim_whenPriorClaimsLessThan3In6Months_thenNotHighRisk() {
        WarrantyService service = new WarrantyService(repository);
        String serial = "SN-10001";
        LocalDate claimDate = LocalDate.of(2026, 4, 1);
        LocalDate purchaseDate = LocalDate.of(2025, 7, 1);
        LocalDate windowStart = claimDate.minusMonths(6);

        when(repository.countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate)))
                .thenReturn(2L);

        WarrantyService.ValidationResult result =
                service.validateClaim(serial, PartCategory.ENGINE, purchaseDate, claimDate);

        assertThat(result.eligible()).isTrue();
        assertThat(result.highRisk()).isFalse();
        assertThat(result.status()).isEqualTo(ValidationStatus.ELIGIBLE);
        assertThat(result.riskScore()).isEqualTo(0.3);
        verify(repository).countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate));
    }

    @Test
    @SuppressWarnings("unused") // invoked by JUnit
    void validateClaim_whenPriorClaimsExactly3In6Months_thenHighRiskBecauseNewClaimWouldExceed3() {
        WarrantyService service = new WarrantyService(repository);
        String serial = "SN-20002";
        LocalDate claimDate = LocalDate.of(2026, 4, 1);
        LocalDate purchaseDate = LocalDate.of(2025, 7, 1);
        LocalDate windowStart = claimDate.minusMonths(6);

        when(repository.countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate)))
                .thenReturn(3L);

        WarrantyService.ValidationResult result =
                service.validateClaim(serial, PartCategory.HYDRAULIC, purchaseDate, claimDate);

        assertThat(result.eligible()).isTrue();
        assertThat(result.highRisk()).isTrue();
        assertThat(result.status()).isEqualTo(ValidationStatus.HIGH_RISK);
        assertThat(result.riskScore()).isEqualTo(0.9);
        verify(repository).countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate));
    }

    @Test
    @SuppressWarnings("unused") // invoked by JUnit
    void validateClaim_whenPriorClaimsGreaterThan3In6Months_thenHighRisk() {
        WarrantyService service = new WarrantyService(repository);
        String serial = "SN-30003";
        LocalDate claimDate = LocalDate.of(2026, 4, 1);
        LocalDate purchaseDate = LocalDate.of(2025, 7, 1);
        LocalDate windowStart = claimDate.minusMonths(6);

        when(repository.countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate)))
                .thenReturn(7L);

        WarrantyService.ValidationResult result =
                service.validateClaim(serial, PartCategory.TRANSMISSION, purchaseDate, claimDate);

        assertThat(result.eligible()).isTrue();
        assertThat(result.highRisk()).isTrue();
        assertThat(result.status()).isEqualTo(ValidationStatus.HIGH_RISK);
        assertThat(result.riskScore()).isEqualTo(0.9);
        verify(repository).countBySerialNumberAndClaimDateBetween(eq(serial), eq(windowStart), eq(claimDate));
    }
}

