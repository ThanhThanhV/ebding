package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CompetitiveQuotationDto {

    private Long id;
    private String quotationCode;
    private String title;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorCode;
    private String vendorName;
    private Integer quoteVersion;
    private String paymentTermCode;
    private String paymentMethodCode;
    private String commercialTermCode;
    private Instant effectiveDate;
    private Instant expiredDate;
    private String state;
    private Long processInstanceId;

    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;

    private List<CompetitiveQuotationItemDto> items;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.competitive_quotation.getValue());
        workflowConfig.put("refType", Constants.Entity.competitive_quotation.getValue());
        workflowConfig.put("refId", getId());
    }
}
