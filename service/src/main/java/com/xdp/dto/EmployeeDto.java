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
    private Date bod;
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
    //    first bank key
    private String firstBankCode;
    private String firstBankAccount;
    private String firstAccountName;
    //    second bank key
    private String secondBankCode;
    private String secondBankAccount;
    private String secondAccountName;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String workStatus;
}
