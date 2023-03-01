package com.xdp.dto;

import com.xdp.bsrlib.utils.enums.*;
import com.xdp.lib.utils.MessageContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.*;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PortalUserCreateDto {
//    private Date createDate;
//    private Date modifiedDate;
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
    private Date birthDate;
    private String state;
    private String locale;
    private String fullName;
    private String phone;
}
