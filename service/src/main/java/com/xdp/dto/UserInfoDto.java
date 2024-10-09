package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Temporal;
import java.util.Date;
import java.util.List;

import static jakarta.persistence.TemporalType.TIMESTAMP;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class UserInfoDto {
    private String id;
    private Long companyId;
    private String createBy;
    private String updateBy;
    private Date createDate;
    private Date modifiedDate;
    private String realmId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String middleName;
    private String fullName;
    private String phone;
    private String locale;
    private String state;
    private boolean status;
}
