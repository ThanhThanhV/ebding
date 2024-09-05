package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class  SubmitBiddingPackageDocumentCommand {
    @NotNull
    private String biddingPackageCode;
//    @NotNull
    private String biddingPackageVendorId;
    @NotNull
    private List<String> documents; // dánh ách hồ sơ
    @NotNull
    private List<String> partNumbers; // dánh ách hồ sơ
    private String state; // dánh ách hồ sơ
    private String reason; // dánh ách hồ sơ
//    @NotNull
//    private String vendorSelectionPlanId;

}
