package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PaymentTermDetail {
    private String timeNo;
    private String percentage;
    private String deadlinePayDate;
    private BigDecimal price;
    private String timeUnit;
    private String mileStone;
    private String note;
}
