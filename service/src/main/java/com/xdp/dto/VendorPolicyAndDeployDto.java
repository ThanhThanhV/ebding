package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class VendorPolicyAndDeployDto {
    private String vendorId;
    private String vendorCode; // Mã nhà thầu đề xuất
    private String vendorName; // Tên nhà thầu đề xuất
    private String vendorMail; // Mail nhà thầu đề xuất
    private String vendorPhone; // SĐT nhà thầu đề xuất
    private String reportNumber;
    private Date reportDate;
    private String reason;
    private String taxIdentificationNumber; // mã số thuế
    private String createSource; // nguồn tạo
}
