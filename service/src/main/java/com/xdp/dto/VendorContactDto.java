package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VendorContactDto {
    private String id;
    private String name;
    private String position;
    private String phoneNumber;
    private String email;
}
