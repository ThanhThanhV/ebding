package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
@Valid
public class BiddingPackageVendorUpdateCommand implements Serializable {
    private String representative; // người đại diện
    private String email;
    private String phoneNumber;
//    private String state;
//    private String policyDeployId;
    private String userId;
    private Date submitDate;
    private String submitMethod;
    private String formalName;
}
