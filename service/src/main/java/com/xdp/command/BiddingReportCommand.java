package com.xdp.command;

import com.xdp.utils.ValidList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingReportCommand implements Serializable {
    @NotNull
    private String type;
//    private String state;
    @NotNull
    private String biddingPackageCode;
    private String biddingPackageName;
    private String vendorSelectionMethod;
    private String biddingType;
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date emitDate; // ngày phát hành
    @Valid
    private ValidList<DecisionCommand> decisions; // quyết định
    private List<DecisionCommand> letters; // công văn
//    @NotNull
    private Object propose; // kiến nghị, có thể là string hoặc json
    private List<BiddingReportNegotiateContractCommand> negotiateContract; // Đàm phán hợp đồng
    private List<BiddingReportEvaluationResultCommand> evaluationResult; // kết quả đánh giá
//    @NotNull
    private String reason; // lý do
    private String evaluationDate; // lý do
    private String additionalContent; // lý do
    private String reportNumber;
    private String evaluationMethods;
    private String supplement;
    private String codeTBMT;
}
