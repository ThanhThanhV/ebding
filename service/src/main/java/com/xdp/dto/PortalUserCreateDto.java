package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class PortalUserCreateDto {
//    private Instant createDate;
//    private Instant modifiedDate;
//    private String version;
//    private String status;
    private String companyId;
//    private String createBy;
//    private String updateBy;
    private String id;
    private String realmId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String middleName;
    private Instant birthDate;
    private String state;
    private String locale;
    private String fullName;
    private String phone;
}
