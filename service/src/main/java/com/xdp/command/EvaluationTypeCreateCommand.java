package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class EvaluationTypeCreateCommand  implements Serializable {
    @NotBlank
    private String evaluationFormId;
    private boolean isForBidding;
    private boolean isChange;
    private String evaluationMethod;
    private String score;
    private Integer minScore;
    private Integer percentageScoreTech;
    private Integer percentageScorePrice;
    private String evaluationId;
    private String evaluationName;
    private String evaluationCode;
    private Integer totalScore;
    private String partCode;
    private BigDecimal totalBaseAmount;
    private BigDecimal averageAnnualRevenue;
    private BigDecimal sameContractAmount;
    private BigDecimal financialResourceAmount;
    private Integer number;
    private Boolean splitPart;
    private List<EvaluationCriteriaCreateCommand> criteriaList;

    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    @Log4j2
    public static class EvaluationCriteriaCreateCommand implements Serializable{
        private String description; //mô tả
        private String request; //yêu cầu
        private String evaluationContent;//nội dung đánh giá
        private String evaluationRequest;//nội dung yêu cầu
        private String requirementContent; //nội dung kiểm tra
        private Integer score; //mức điểm
        private String note; //ghi chú
        private String criteria;// tiêu chí
        private String role; // vị trí
        private String totalExperience; //tổng số năm kinh nghiệm
        private String sameExperience;// kinh nghiệm tương tự
        private String qualification; // trình độ chuyên môn
        private String target; // chỉ tiêu
        private String evaluationId;
        private String document;
        //    nha thau doc lap
        private String independentContractor;
        //    tong cac thanh vien lien danh
        private String allConsortiumMembers;
        //    moi thanh vien lien danh
        private String eachConsortiumMember;
        //    it nhat mot thanh vien lien danh
        private String leastConsortiumMember;
        //    nha thau phu dac biet
        private String specialSubcontractors;
        //    id cua tieu chi danh gia tren md
        private String evaluationCriteriaId;
        //    id cua chi tiet chi tieu thuoc tieu chi danh gia ben master data
        private String evaluationSpecDetailId;
        private Integer quantity;
//        danh sach code cua danh sach chi tieu de lam danh gia tai chinh
        private String shortenCode;
//        bidding form
        private String biddingForm;
//        van bang, chung chi
        private String certificate;
//        so thu tu
        private Integer number;
        private Integer belong;
        private String parentNumber;
        private String indexNumber;
        private Integer minimumScore;
        private Integer maximumScore;
        private String partCode;
    }
}
