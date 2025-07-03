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
public class NegotiationBuyerDto {
    private String name;
    private String employeeName;
    private String employeeId;
    private String part;
    private String role; // người đại diện
    private String signName;
    private String position;
    private String phone;
    private String fax;
    private String address;
}
