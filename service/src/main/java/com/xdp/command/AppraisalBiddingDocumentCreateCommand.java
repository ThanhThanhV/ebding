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
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AppraisalBiddingDocumentCreateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private Long biddingDocumentId;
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
