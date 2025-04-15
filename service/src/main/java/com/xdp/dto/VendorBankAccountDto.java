package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VendorBankAccountDto {
    private String id;
    private Long bankId;
    private Long countryId;
    private String accountNumber;
    private String accountHolder;
    private String iban;
}
