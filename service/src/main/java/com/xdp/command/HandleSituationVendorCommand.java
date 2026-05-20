package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
