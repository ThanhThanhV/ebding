package com.xdp.command;

import com.xdp.dto.BiddingDocumentPartDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AppraisalBiddingDocumentCreateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private String biddingDocumentId;
    private String biddingDocumentCode;
    private List<String> decisionId;
    private List<String> legalGround; // căn cứ pháp lí
    private String legalGroundOpinion; // ý kiến căn cứ pháp lí
    private List<String> biddingDocumentContent; // nội dung HSMT
    private String biddingDocumentContentOpinion; // ý kiến nội dung HSMT
    private String opinionOther; // các ý kiến khác biệt
    private String opinionOtherContent; // nội dung các ý kiến khác biệt
    private String biddingDocumentContentComment; // nhận xét về nội dung HSMT
    private String accept;
    private List<String> employee;
}
