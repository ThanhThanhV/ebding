package com.xdp.dto;

import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PriceStandardDto {
    private Long id;
    private Long companyId;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;

    private String name; // "Tên*"
    private List<Integer> priceSource; // "Nguồn giá*"
    private String currencyId; // "Loại tiền tệ"
    private String pricingCondition; // "Điều kiện tính"
    private Instant startDate; // "Ngày bắt đầu"
    private Instant endDate; // PriceStandardNgày Kết thúc"
    private Long processInstanceId;
    private String state;
    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.price_standard.getValue());
        workflowConfig.put("refType", Constants.Entity.price_standard.getValue());
        workflowConfig.put("refId", getId());
    }
}