package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class EvaluationDocumentCheckDto {
    private String id;
    private String biddingCode;
    private String vendorCode;
    private String vendorName;
    private String vendorShortName;
    private String partCode;
    private String status;
    private Boolean isDone;
}
