package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PortalCreateUserCommand implements Serializable {
    private String bpVendorId; // bidding package vendor
    @NotNull
    private String vendorCode;
//    @NotNull
    private Long companyId;
    @NotNull
    private String password;
    @NotNull
    private String email;
    @NotNull
    private Integer status;

//    private String firstName;
//    private String lastName;
//    private String middleName;
    private String fullName;
    private Date birthDate;
    private String phoneNumber;

}
