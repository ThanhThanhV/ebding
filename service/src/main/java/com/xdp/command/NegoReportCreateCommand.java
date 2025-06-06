package com.xdp.command;

import com.xdp.dto.DecideDto;
import com.xdp.dto.NegoPartDto;
import com.xdp.dto.NegotiationBuyerDto;
import com.xdp.dto.NegotiationVendorDto;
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
public class NegoReportCreateCommand implements Serializable {
    private Long id;
    private String state;
    private String type; // loại công văn đàm phán, biên bản đàm phán hợp đồng, báo cáo kết quả đàm phán 1 2
    private String biddingCode;
    private String biddingName;
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    private String vendorSelectionType;// hình thức lựa chọn nhà thầu
    private String priceBidding;//giá gói thầu
    private String typeContract;// loại hợp đồng
    private String vendorCode;// loại hợp đồngs
    private List<NegotiationBuyerDto> negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private NegotiationVendorDto negotiationVendorName;
    private List<NegotiationVendorDto> negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private List<DecideDto> decision; // quyết định  --> lưu json
    private Date negotiationDate;
    private String reportNumber; // số báo cáo/biên bản
    private String supplement;

    private List<NegoReportDetailCreateUpdateCommand> details;
    private List<NegoPartDto> parts;


}
