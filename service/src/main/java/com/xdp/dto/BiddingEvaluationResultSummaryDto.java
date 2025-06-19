package com.xdp.dto;

import com.xdp.model.BiddingVendorEvaluation;
import lombok.Data;

import java.util.List;

@Data
public class BiddingEvaluationResultSummaryDto {

    private Long id;
    private Long biddingDocumentId; // ID của hồ sơ mời thầu
    private String biddingCode;
    private String evaluationMethod; // lowest_price, combined_technical_price
    private Integer technicalWeight; // Tỷ trọng kỹ thuật %
    private Integer financialWeight; // Tỷ trọng tài chính %
    private String notes;
    private String state;
    private Long processInstanceId;

    List<BiddingVendorEvaluation> evaluationsDetails;
}
