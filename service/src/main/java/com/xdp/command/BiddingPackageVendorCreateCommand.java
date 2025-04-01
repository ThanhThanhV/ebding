package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
@Valid
public class BiddingPackageVendorCreateCommand implements Serializable {
    @NotNull
    private String biddingPackageCode;
    @NotNull
    private String code;
    private String formalName;
    private String shortName;
    private String addressVendor;
    private String taxIdentificationNumber;
    private String representative; // người đại diện
    private String email;
    private String phoneNumber;
    private String state;
    private Long policyDeployId;
    private String userId;
    private Date submitDate;
    private String submitMethod;
    private String createSource;
    private Integer supplierType; // ASL or BSL
    private Integer contractedGoodsServices; // Hàng hoá dịch vụ có hợp đồng nguyên tắc không?
    private String selectionReason;//Lí do lựa chọn nhà cung cấp;
    private List<String> partCodes;
}
