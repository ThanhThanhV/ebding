package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingDocumentCreateCommand implements Serializable {
    private String type;
    private String biddingId;
    private String biddingCode;
    private String code;
    private Instant biddingDocumentReleaseDate;
    private String numberDecision;
    @NotEmpty(message = "name is not empty")
    private String biddingDocumentName;
    private String biddingType;
    private String biddingMethod;
    private String sourceFund;
    private String contractMethod;
    private String processTime; //Thờid gian giao hàng (cả cho mời chào giá)
//    @NotNull(message = "effectiveBiddingDocumentTime is not empty")
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
//    @NotEmpty(message = "effectiveBiddingDocumentUnit is not empty")
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    private String serviceLocation;// cho HSYC // địa điểm giao hàng (cả cho mời chào giá)
    private String bidCoverValue; // đảm bảo sự thầu
    private String bidCoverUnit;
    private Long bidEffectiveCoverTime; // hiệu lực cảu đảm bảo dự thầu, hiệu lực báo giá (cả cho mời chào giá)
    private String bidEffectiveCoverUnit; // đơn vị hiệu lực báo giá (cả cho mời chào giá)
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    private String conductSurvey; // tổ chức khảo sát hiện trường
    private String alternativeTechnicalPlan; //nộp phương án kỹ thuật
    private Instant closedBiddingDate;
    private Instant openedBiddingDate;
    private String specialSubvendor;
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    private String rangeWorking; // phạm vi công việc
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
    private String bdState;
    // @@@End - cho HSMCG
}
