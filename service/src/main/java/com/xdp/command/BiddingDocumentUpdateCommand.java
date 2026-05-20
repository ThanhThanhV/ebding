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
public class BiddingDocumentUpdateCommand implements Serializable {
//    @NotNull(message = "effectiveBiddingDocumentTime is not empty")
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
//    @NotEmpty(message = "effectiveBiddingDocumentUnit is not empty")
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    @Column(columnDefinition = "varchar(255)")
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    private String serviceLocation;// cho HSYC // địa điểm giao hàng
    private String bidCoverValue; // đảm bảo sự thầu
    private Long bidEffectiveCoverTime; // hiệu lực cảu đảm bảo dự thầu
    private String bidEffectiveCoverUnit;
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @Column(columnDefinition = "varchar(255)")
    private String alternativeTechnicalPlan; //nộp phương án kĩ thuật
    @NotEmpty(message = "specialSubvendor is not empty")
    private String specialSubvendor;
    @Column(columnDefinition = "varchar(4000)")
    private String rangeWorkingForSubvendor;
    private String otherSourceFund;
    private String vendorSelectionId;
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
    private String biddingDocumentName;
    // @@@End - cho HSMCG
}
