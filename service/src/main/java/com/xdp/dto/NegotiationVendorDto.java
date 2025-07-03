package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegotiationVendorDto {
    private String vendorCode;
    private String vendorName;
    private String email;
    private String representName; // người đại diện
    private String role;
    private String price;
    private String rank;
    private Boolean negotiation;
    private String sendStatus;
    private String position;
    private String phone;
    private String fax;
    private String address;
}
