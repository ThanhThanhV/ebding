package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class Vendor2Dto {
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
    //
//    //thong tin lien he
//
    private String vendorContactname;
    //
    private String position;
    //
    private String vendorContactPhoneNumber;
    //
    private String vendorContactEmail;
    //    //danh sach tai san ngan hang
//
    private Long bankId;
    //
    private Long countryId;
    //
    private String accountNumber;

    private String accountHolder;

    private String iban;

    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    //private String id;
//    private String companyId;
//    private String code;
//    private String formalName;
//    private String shortName;
//    private String phoneNumber;
//    private String taxIdentificationNumber;
//    private String address;
//    private String email;
    private List<Long> businessArea;
    private String legalRepresentative;
    //    private String position;
    private String supplierType; // ASL or BSL
    private Boolean isBlacklisted;
    //    private String taxCode;
//    private String type;
//    private Boolean isInternal; // NCC noi bo ABC
//    private Long vendorRatingId;
//    private Integer status;
//    private String createBy;
//    private Instant createDate;
//    private String updateBy;
//    private Instant modifiedDate;
//    private Long version;
//
//    private Set<VendorContactDto> contacts = new LinkedHashSet<>();
    private Set<VendorBankAccountDto> bankAccounts = new LinkedHashSet<>();
}