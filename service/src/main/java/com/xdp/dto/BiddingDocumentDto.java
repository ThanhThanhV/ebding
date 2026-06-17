package com.xdp.dto;

import com.xdp.command.EvaluationFormV2Command;
import com.xdp.model.EvaluationFormV2;
import com.xdp.utils.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingDocumentDto {
    private String uuid;
    private Long id;
    private String typeDocument;
    private String biddingId;
    private String biddingCode;
    private String code;
    private Instant biddingDocumentReleaseDate;
    private String numberDecision;
    private String biddingType;
    private String biddingMethod;
    @Column(columnDefinition = "nvarchar(255)")
    private String sourceFund;
    private String contractMethod;
    @Column(columnDefinition = "nvarchar(500)")
    private String biddingDocumentName;
    private String processTime;
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    @Column(columnDefinition = "nvarchar(255)")
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    private String serviceLocation;// cho HSYC // địa điểm giao hàng
    private String bidCoverValue; // đảm bảo sự thầu
    @Column(columnDefinition = "nvarchar(255)")
    private String bidCoverUnit;
    private Long bidEffectiveCoverTime; // hiệu lực cảu đảm bảo dự thầu
    private String bidEffectiveCoverUnit;
    @Column(columnDefinition = "nvarchar(255)")
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    @Column(columnDefinition = "nvarchar(255)")
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @Column(columnDefinition = "nvarchar(255)")
    private String alternativeTechnicalPlan; //nộp phương án kĩ thuật
    private Instant closedBiddingDate;
    private Instant openedBiddingDate;
    @Column(columnDefinition = "nvarchar(255)")
    private String specialSubvendor;
    @Column(columnDefinition = "nvarchar(4000)")
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    private String rangeWorking; // phạm vi công việc
    private String state;
    private String vendorSelectionId;
    private String otherSourceFund;
    private List<BiddingDocumentPartDto> biddingDocumentPartDto;
    private EvaluationFormV2Command evaluationForm;
    // @@@Start - cho HSMCG
    private String currencyCode;
    private String notes;
    private String payExpire;
    private Instant submitExpire; // thời điểm hết hạn nộp chào giá
    private String receiveLocal;
    private String contact;
    private String requireContent;
    private String handoverTime;
    // @@@End - cho HSMCG

    private Long processInstanceId;
    @Schema(description = "Workflow Config")
    @Builder.Default
    Map<String, Object> workflowConfig = new HashMap<>();

    public void buildConfigWorkflow() {
        if (workflowConfig == null) {
            workflowConfig = new HashMap<>();
        }
        workflowConfig.put("refApp", Constants.APPLICATION);
        workflowConfig.put("refEntity", Constants.Entity.bidding_document.getValue());
        workflowConfig.put("refType", Constants.Entity.bidding_document.getValue());
        workflowConfig.put("refId", getId());
    }
}
