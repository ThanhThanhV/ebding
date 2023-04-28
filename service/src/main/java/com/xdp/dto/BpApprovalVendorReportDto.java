package com.xdp.dto;

import com.xdp.model.BpApprovalVendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BpApprovalVendorReportDto {
    private String id;
    private String partCode;
    private String remark;
    private String summary;
    private String extensionTerms;
    private String paymentTerms;
    private String biddingPackageApprovalId;
    private List<BpApprovalVendor> vendors;
}
