package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ProposeContractorCommand implements Serializable {
    private String vendorCode;
    private String vendorName;
    private String partCode;
    private BigDecimal bidAmount;
    private String contractType;
    private String executionTime;
    private String otherContent;
}
