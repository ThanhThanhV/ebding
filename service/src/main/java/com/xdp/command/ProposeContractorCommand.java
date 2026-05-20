package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ProposeContractorCommand implements Serializable {
    private String vendorCode;
    private String vendorName;
    private String partCode;
    private BigDecimal bidAmount;
    private String contractType;
    private String executionTime;
    private String otherContent;
    //    Kiến nghị của Tổ chuyên gia về kết quả lựa chọn nhà thầu *
    private String expertTeamPropose;
}
