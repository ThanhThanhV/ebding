package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDto {
    private String id;
    private Long companyId;
    private String code;
    private String fullName;
    private String email;
    private String department;
    private DepartmentDto departmentDto;
    private String identityCardNumber;
    private String gender;
    private Instant bod;
    private String address;
    private String otherName;
    private String city;
    private String district;
    private String jobTitle;
    private String positionTitle;
    private String position;
    private String mobilePhone;
    private String hiStaffUsername;
    private String hiStaffId;
    // first bank key
    private String firstBankCode;
    private String firstBankAccount;
    private String firstAccountName;
    // second bank key
    private String secondBankCode;
    private String secondBankAccount;
    private String secondAccountName;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Long version;
    private String workStatus;
    private String orgCode;
    private String orgName;
    private String positionCode;
    private OrganizationDto organizationDto;
    private String userId;
    // org from master data
    private Map<String, Object> org;

    private String avatar;
    private String bankBranch;
    private Long bankId;
    private String cardNo;
    private Instant endDate;
    private Instant endProbationaryDate;
    private String identityType;
    private Long levelId;
    private Long managerId;

    private Long orgId;
    private Long perId;
    private Long positionId;
    private Instant startDate;
    private String state;
    private String taxId;
    private Instant      taxIssueDate;
    private String taxIssuePlace;
    private Long titleId;
    private String type;
    private String userMappingId;
    private String workEmail;
    private String jobId;
}
