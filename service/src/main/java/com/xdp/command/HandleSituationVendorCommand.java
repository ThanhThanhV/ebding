package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class HandleSituationVendorCommand {
//    ma nha thau
    private String vendorCode;
    private String vendorName;
//    xep hang
    private String rank;
//    gia du thau
    private BigDecimal bidAmount;
//    email
    private String email;
//    moi dam phan
    private Boolean negotiationInvitation;
//  trang thai dam phan
    private String state;
}
