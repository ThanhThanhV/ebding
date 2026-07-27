package com.xdp.dto;


import com.xdp.utils.JsonUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BudgetAdjustDto {
    private String partCode; //phần công việc 1 2
    private String budgetAdjustVendor; // điều chỉnh dự toán --> lưu json
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    private String budgetAdjustDecision; // số quyết định dự toán --> lưu json
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh

    public List<NegotiationVendorDto> getBudgetAdjustVendor() {
        try {
            if (this.budgetAdjustVendor == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.budgetAdjustVendor, NegotiationVendorDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getBudgetAdjustDecision() {
        try {
            if (this.budgetAdjustDecision == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.budgetAdjustDecision, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
