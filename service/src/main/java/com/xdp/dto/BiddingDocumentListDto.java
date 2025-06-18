package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingDocumentListDto {
    private String uuid;
    private Long id;
    private String typeDocument;
    private String biddingId;
    private String biddingCode;
    private String biddingDocumentName;
    private String code;
    private Date biddingDocumentReleaseDate;
    private String numberDecision;
    private String biddingType;
    private String biddingMethod;
    private String state;
    private String stateAppraisalBiddingDocument;
    private String vendorSelectionId;
    private Long appraisalBiddingDocumentId;
    private Date createDate;
    private String createBy;
    private String processTime;
    private Boolean haveTeam;
    private String otherSourceFund;
    private String contractMethod;
    private String bidPackageState;
    private String evaluationMethod; // Phương pháp đánh giá Hồ sơ dự thầu
    private Double technicalScore; // Tỷ trọng điểm kỹ thuật
    private Double scale; // Thang điểm

    private String bdState;
    private Long processInstanceId;
}
