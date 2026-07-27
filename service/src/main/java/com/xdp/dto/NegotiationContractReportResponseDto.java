package com.xdp.dto;


import com.xdp.utils.JsonUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NegotiationContractReportResponseDto {
    private String id;
    private String biddingCode;
    private String biddingName;
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    private String vendorSelectionType;//hình thức lựa chọn nhà thầu
    private String priceBidding;//giá gói thầu
    private String typeContract;// loại hợp đồng
    private String timeExecute;// thời gian thực hiện hợp đồng
    private String decision; // cơ sở pháp lý --> lưu json
    private String type;
    private String state;
    private NegotiationContractReportDetailDto details;

    public List<DecideDto> getDecision() {
        try {
            if (this.decision == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.decision, DecideDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
