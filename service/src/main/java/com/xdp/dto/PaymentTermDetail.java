package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PaymentTermDetail {
    private String timeNo;
    private String percentage;
    private String deadlinePayDate;
    private BigDecimal price;
    private String timeUnit;
    private String mileStone;
    private String note;
}
