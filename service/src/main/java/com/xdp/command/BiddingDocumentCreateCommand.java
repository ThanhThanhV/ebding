package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.persistence.Column;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingDocumentCreateCommand implements Serializable {
    private String type;
    private String biddingId;
    private String code;
    private Date biddingDocumentReleaseDate;
    private String numberDecision;
    @Column(columnDefinition = "nvarchar", length = 400)
    private String biddingDocumentName;
    private String processTime;
    private Long effectiveBiddingDocumentTime; // thời gian hiệu lực của HSDT
    private String effectiveBiddingDocumentUnit; // đơn vị hiệu lực của HSDT
    private Long warrantyTime;// cho HSYC // thời hạn bảo hành
    @Column(columnDefinition = "nvarchar")
    private String warrantyUnit;// cho HSYC // đơn vị thời hạn bảo hành
    private String serviceLocation;// cho HSYC // địa điểm giao hàng
    private Long bidCoverValue; // đảm bảo sự thầu
    @Column(columnDefinition = "nvarchar")
    private String bidCoverUnit;
    private Long bidEffectiveCoverTime; // hiệu lực cảu đảm bảo dự thầu
    private String bidEffectiveCoverUnit;
    @Column(columnDefinition = "nvarchar")
    private String multiPartBidding; // gói thầu đc chia thành nhiều phần
    @Column(columnDefinition = "nvarchar")
    private String conductSurvey; // tổ chức khảo sát hiện trường
    @Column(columnDefinition = "nvarchar")
    private String alternativeTechnicalPlan; //nộp phương án kĩ thuật
    private Date closedBiddingDate;
    private Date openedBiddingDate;
    @Column(columnDefinition = "nvarchar")
    private String specialSubvendor;
    @Column(columnDefinition = "nvarchar", length = 4000)
    private String rangeWorkingForSubvendor;
    private String evaluationId; // tiêu chuẩn đánh giá
    private String rangeWorking; // phạm vi công việc

    private BiddingDocumentPartDto biddingDocumentPartDto;
}
