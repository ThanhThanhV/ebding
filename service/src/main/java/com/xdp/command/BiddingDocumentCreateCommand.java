package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.persistence.Column;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingDocumentCreateCommand implements Serializable {
    private String type;
    private String biddingId;
    private String biddingCode;
    private String code;
    private Date biddingDocumentReleaseDate;
    private String numberDecision;
    @NotEmpty(message = "name is not empty")
    private String biddingDocumentName;
    private String biddingType;
    private String biddingMethod;
    private String sourceFund;
    private String contractMethod;
    private String processTime;
    @NotNull(message = "effectiveBiddingDocumentTime is not empty")
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
    @NotEmpty(message = "effectiveBiddingDocumentUnit is not empty")
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    private String serviceLocation;// cho HSYC // địa điểm giao hàng
    private Long bidCoverValue; // đảm bảo sự thầu
    private String bidCoverUnit;
    @NotNull(message = "bidEffectiveCoverTime is not empty")
    private Long bidEffectiveCoverTime; // hiệu lực cảu đảm bảo dự thầu
    @NotEmpty(message = "bidEffectiveCoverUnit is not empty")
    private String bidEffectiveCoverUnit;
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    @NotEmpty(message = "conductSurvey is not empty")
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @NotEmpty(message = "alternativeTechnicalPlan is not empty")
    private String alternativeTechnicalPlan; //nộp phương án kĩ thuật
    private Date closedBiddingDate;
    private Date openedBiddingDate;
    @NotEmpty(message = "specialSubvendor is not empty")
    private String specialSubvendor;
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    private String rangeWorking; // phạm vi công việc
    private String vendorSelectionId;
    private List<BiddingDocumentPartDto> biddingDocumentPartDto;
}
