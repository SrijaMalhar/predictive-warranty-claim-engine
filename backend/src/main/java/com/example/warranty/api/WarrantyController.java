package com.example.warranty.api;

import com.example.warranty.domain.PartCategory;
import com.example.warranty.domain.WarrantyClaim;
import com.example.warranty.service.WarrantyService;
import com.example.warranty.service.ValidationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/claims")
@Validated
public class WarrantyController {

    private final WarrantyService warrantyService;

    public WarrantyController(WarrantyService warrantyService) {
        this.warrantyService = warrantyService;
    }

    public record ClaimSubmissionRequest(
            @NotBlank String serialNumber,
            @NotNull PartCategory partCategory,
            @NotNull LocalDate purchaseDate,
            @NotNull LocalDate claimDate
    ) {}

    public record ClaimSubmissionResponse(
            String claimId,
            String serialNumber,
            PartCategory partCategory,
            LocalDate purchaseDate,
            LocalDate claimDate,
            double riskScore,
            boolean eligible,
            boolean highRisk,
            ValidationStatus status
    ) {
        static ClaimSubmissionResponse from(WarrantyClaim claim, WarrantyService.ValidationResult result) {
            return new ClaimSubmissionResponse(
                    claim.getClaimId(),
                    claim.getSerialNumber(),
                    claim.getPartCategory(),
                    claim.getPurchaseDate(),
                    claim.getClaimDate(),
                    claim.getRiskScore(),
                    result.eligible(),
                    result.highRisk(),
                    result.status()
            );
        }
    }

    @PostMapping("/preview")
    public ResponseEntity<WarrantyService.ValidationResult> preview(@Valid @RequestBody ClaimSubmissionRequest request) {
        return ResponseEntity.ok(
                warrantyService.validateClaim(
                        request.serialNumber(),
                        request.partCategory(),
                        request.purchaseDate(),
                        request.claimDate()
                )
        );
    }

    @PostMapping("/validate")
    public ResponseEntity<WarrantyService.ValidationResult> validate(@Valid @RequestBody ClaimSubmissionRequest request) {
        return preview(request);
    }

    @PostMapping
    public ResponseEntity<?> submit(@Valid @RequestBody ClaimSubmissionRequest request) {
        WarrantyService.ValidationResult validation = warrantyService.validateClaim(
                request.serialNumber(),
                request.partCategory(),
                request.purchaseDate(),
                request.claimDate()
        );

        if (!validation.eligible()) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(validation);
        }

        WarrantyClaim saved = warrantyService.submitClaim(
                request.serialNumber(),
                request.partCategory(),
                request.purchaseDate(),
                request.claimDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(ClaimSubmissionResponse.from(saved, validation));
    }
}

