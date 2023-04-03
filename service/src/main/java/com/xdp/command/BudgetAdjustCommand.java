package com.xdp.command;

import com.google.gson.Gson;
import com.xdp.dto.DecideDto;
import com.xdp.dto.NegotiationVendorDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BudgetAdjustCommand {
    private Boolean checkBudgetAdjust;
    private  List<NegotiationVendorDto> budgetAdjustVendor; // điều chỉnh dự toán --> lưu json
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    private List<DecideDto> budgetAdjustDecision; // số quyết định dự toán --> lưu json
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh

}
