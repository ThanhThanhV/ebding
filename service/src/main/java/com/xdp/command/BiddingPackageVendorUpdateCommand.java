package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Valid
public class BiddingPackageVendorUpdateCommand implements Serializable {
    private String representative; // người đại diện
    private String email;
    private String phoneNumber;
//    private String state;
//    private String policyDeployId;
    private String userId;
    private Instant submitDate;
    private String submitMethod;
    private String formalName;
}
