package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiationLetterCommand {

    private Long id;
    private Long detailId;

    // Main report info
    @NotBlank(message = "Bidding code is required")
    private String biddingCode;

    private String biddingName;
    private String vendorSelectionMethod;
    private String vendorSelectionType;
    private String priceBidding;

    // Letter detail info
    @NotNull(message = "Negotiation date is required")
    private Instant negotiationDate;

    @NotBlank(message = "Negotiation location is required")
    private String negotiationLocation;

    @NotBlank(message = "Vendor code is required")
    private String vendorCode;

    @NotBlank(message = "Contact employee ID is required")
    private String contactEmployeeId;

    private String contactPhone;
}