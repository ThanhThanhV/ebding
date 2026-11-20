package com.xdp.dto;


import com.xdp.utils.JsonUtils;
import com.xdp.utils.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class NegotiationReportDto {
    private String biddingCode;
    private String biddingName;
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    private String vendorSelectionType;//hình thức lựa chọn nhà thầu
    private String priceBidding;//giá gói thầu
    private String typeContract;// loại hợp đồng
    private String timeExecute;// thời gian thực hiện hợp đồng
    private String type;
    private String vendorCode;
    private String state;
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private String negotiationVendorName;
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Instant negotiationDate; // thành phần đàm phán 1 2 3 --> lưu json
    private List<NegotiationReportDetailDto> details;
    private String decision; // quyết định  --> lưu json
    private String supplement;
    private String reportNumber;
    private Long processInstanceId;
    private String biddingState;
    private String part;
    private List<NegoPartDto> negoPartDtos;

    /** Cấu hình quy trình cho WorkflowTab — dùng chung với công văn đàm phán (cùng entity negotiation_contract_report). */
    @Builder.Default
    private Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow(Long id) {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.negotiation_contract_report.getValue());
        workflowConfig.put("refType", Constants.Entity.negotiation_contract_report.getValue());
        workflowConfig.put("refId", id);
    }

    public List<NegotiationBuyerDto> getNegotiationBuyer() {
        try {
            if (this.negotiationBuyer == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.negotiationBuyer, NegotiationBuyerDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NegoPartDto> getParts() {
        try {
            if (this.part == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.part, NegoPartDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NegotiationVendorDto> getNegotiationVendor() {
        try {
            if (this.negotiationVendor == null) {
                return null;
            }
            return JsonUtils.fromJsonArray(this.negotiationVendor, NegotiationVendorDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public NegotiationVendorDto getNegotiationVendorName() {
        try {
            if (this.negotiationVendorName == null) {
                return null;
            }
            return JsonUtils.fromJson(this.negotiationVendorName, NegotiationVendorDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
