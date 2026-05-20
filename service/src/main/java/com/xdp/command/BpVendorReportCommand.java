package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BpVendorReportCommand implements Serializable {
    private String partCode;
    private String remark;
    private String summary;
    private String extensionTerms;
    private String paymentTerms;
    private List<BpApprovalVendorCommand> vendors;
}
