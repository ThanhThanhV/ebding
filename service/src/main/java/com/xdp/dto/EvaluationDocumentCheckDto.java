package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
