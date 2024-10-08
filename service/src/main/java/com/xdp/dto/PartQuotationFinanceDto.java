package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PartQuotationFinanceDto {
    private String id;
    private String evaluationType;
    private String evaluationName;
    private Date evaluationDate;
    private String vendorCode; // mã nhà thầu đánh giá
    private String vendorName; // mã nhà thầu đánh giá
    private String biddingCode; // mã gói thầu
    private String evaluationId; // loại đánh giá, lưu id
    private String evaluationMethod; // phương pháp đánh giá
    private String result; // kết quả
    private boolean done; // hoàn thành đánh giá hay chưa
    private String rank; // xếp hạng
    private Integer maxScore;
    private Integer minScore;
    @Column(columnDefinition = "nvarchar(255)")
    private String comment; // ý kiến
    private String status;
    private String state;
    private String reOffer;
    private Integer numberEva;

    //quy trinh
    private String edpState;
    private Long processInstanceId;
    private Long evaluationDocumentProcessId;
}
