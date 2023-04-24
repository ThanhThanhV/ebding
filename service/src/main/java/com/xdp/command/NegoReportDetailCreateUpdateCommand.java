package com.xdp.command;

import com.xdp.dto.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegoReportDetailCreateUpdateCommand implements Serializable {
    private String partCode;
    private String accept;
    private String vendorCode;
    private List<NegotiationBuyerDto> negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private NegotiationVendorDto negotiationVendorName;
    private List<NegotiationVendorDto> negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Date negotiationDate; //1 2 //thời gian đàm phán
    private String selectionPlanId; // phạm vi công việc
    private List<TotalPriceDto> totalPrice;
    private List<ReportCotentDto> reportContent; // nội dung biên bản

}
