package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class RegistryBiddingPackageCommand {
    @NotNull
    private String biddingPackageCode;
    // null if not login
    private String code; // vendorCode
    @NotNull
    private String formalName; // Tên nhà thầu
    private String shortName; //Tên đơn vị viết tắt
    @NotNull
    private String taxIdentificationNumber; // Mã số thuế
    @NotNull
    private String representative; // Người đại diện
    @NotNull
    private String email; // Người đại diện
    @NotNull
    private String phoneNumber; // Người đại diện
    private String userId; // Người đại diện
    private String addressVendor;
}
