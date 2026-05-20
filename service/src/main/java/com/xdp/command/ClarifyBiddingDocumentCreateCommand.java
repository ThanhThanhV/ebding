package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class ClarifyBiddingDocumentCreateCommand implements Serializable {
    private String type; //2 loại làm rõ HSMT/HSDT
    private String biddingCode;
    private String biddingName;
    private String vendorId;
    private Instant bidSubmissionDate; // thời gian nộp thầu
    private String requiredLocationDocument; // vị trí yêu cầu trong hồ sơ
    private String question; // nội dung cần làm rõ
    private String answer; // phản hồi từ chủ đầu tư
    private String note; // ghi chú
    private List<String> sameQuestion; // trùng lặp
    private List<String> tag; // ghi chú
    private Instant responseDate; // thời gian nộp thầu
    private String contentFileId; // thời gian nộp thầu
    private String contentProfile; //Nội dung trong HSDT/HSĐX của nhà thầu
    private String contentEvaluate;  //Nội dung đánh giá trong HSMT/HSYC
}
