package com.xdp.command;

import com.xdp.dto.ReportCotentDto;
import com.xdp.dto.TotalPriceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NegoReportDetailCreateUpdateCommand implements Serializable {
    private String partCode;
    private String vendorCode;
    private String accept;
    private BigDecimal totalSale;
    private String executedContract; // thời gian thực hiện hợp đồng
    private String warrantyPeriod; //thời gian bảo hành
    private Instant negotiationDate; //1 2 //thời gian đàm phán
    private String selectionPlanId; // phạm vi công việc
    private List<TotalPriceDto> totalPrice;
    private List<ReportCotentDto> reportContent; // nội dung biên bản

    private String reportNumber;

}
