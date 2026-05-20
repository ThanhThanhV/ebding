package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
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
