package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingReportProposeCommand implements Serializable {
    @NotNull
    private String partCode; // phần số 1-2-3-4
    @NotNull
    private String propose; // Kiến nghị của phần
    @NotNull
    private String situationReport; // báo cáo tình huồng
    private String situationCase; // loại tình huống: Mời đàm phán, chào lại giá, điều chỉnh dự toán --> HsMethodEnum
    private List<String> vendorCodes; // dánh sách vendor mời đàm phán
}
