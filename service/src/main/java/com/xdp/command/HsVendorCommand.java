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
public class HsVendorCommand implements Serializable {
    private String partCode;
    private String categoryCode;
    private String vendorCode;
    private String vendorName;
    private String email;
    private String rank;
    private BigDecimal bidAmount;
    private Boolean negotiateInvitation;
}
