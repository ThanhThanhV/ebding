package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class VendorPolicyAndDeployDto {
    private String vendorId;
    private String vendorCode; // Mã nhà thầu đề xuất
    private String vendorName; // Tên nhà thầu đề xuất
    private String vendorMail; // Mail nhà thầu đề xuất
    private String vendorPhone; // SĐT nhà thầu đề xuất
    private String reportNumber;
    private Instant reportDate;
    private String reason;
    private String taxIdentificationNumber; // mã số thuế
    private String createSource; // nguồn tạo
}
