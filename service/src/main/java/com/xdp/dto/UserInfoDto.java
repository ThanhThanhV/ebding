package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Temporal;
import java.time.Instant;
import java.util.List;

import static jakarta.persistence.TemporalType.TIMESTAMP;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoDto {
    private String id;
    private Long companyId;
    private String createBy;
    private String updateBy;
    private Instant createDate;
    private Instant modifiedDate;
    private String realmId;
    private String username;
    @JsonProperty("email")
    private String email;
    @JsonProperty("userId")
    private String userId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String fullName;
    private String phone;
    private String locale;
    private String state;
    private boolean status;
}
