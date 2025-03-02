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
public class VendorDto {
    private String id;
    private String companyId;
    private String code;
    private String formalName;
    private String shortName;
    private String phoneNumber;
    private String taxIdentificationNumber;
    private String address;
    private String email;
    private Integer status;
    private String internationalCallingCode;
    private String taxCode;
    private String type;
    private Boolean isInternal; // NCC noi bo ABC
    private Long vendorRatingId;

    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
