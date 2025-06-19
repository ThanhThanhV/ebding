package com.xdp.command;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateVendorCriteriaCommand {

    @NotNull(message = "Bidding document ID is required")
    private Long biddingDocumentId;

    @NotNull(message = "Vendor code is required")
    private String vendorCode;

    @NotNull(message = "Criteria ID is required")
    private String criteriaId; // "eligibility" hoặc "technical"

    private Boolean value; // Chỉ Boolean vì chỉ có 2 trường editable

    private String notes;
}