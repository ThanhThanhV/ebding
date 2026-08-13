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
public class SupplierQuotationDto {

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

    /** Báo giá này là phiên bản mới nhất của (gói mua sắm, NCC) — gate nút Tạo hợp đồng. */
    private Boolean isLatestVersion;

    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;

    private List<SupplierQuotationItemDto> items;

    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.supplier_quotation.getValue());
        workflowConfig.put("refType", Constants.Entity.supplier_quotation.getValue());
        workflowConfig.put("refId", getId());
    }
}
