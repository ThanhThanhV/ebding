package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiationLetterDetailDto {
    private Long id;
    private Instant negotiationDate;
    private String negotiationLocation;
    private String vendorCode;
    private String contactEmployeeId;
    private String contactPhone;
}