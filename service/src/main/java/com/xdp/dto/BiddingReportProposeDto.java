package com.xdp.dto;

import com.xdp.command.DecisionCommand;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportProposeDto {
    private String partCode; // phần số 1-2-3-4
    private String propose; // Kiến nghị của phần
    private String situationReport; // báo cáo tình huồng
    private String situationCase; // loại tình huống: Mời đàm phán, chào lại giá, điều chỉnh dự toán --> HsMethodEnum
    private List<String> vendorCodes; // dánh sách vendor mời đàm phán
}
