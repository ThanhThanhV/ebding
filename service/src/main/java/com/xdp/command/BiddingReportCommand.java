package com.xdp.command;

import com.xdp.utils.ValidList;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingReportCommand implements Serializable {
    private String type;
//    private String state;
    @NotNull
    private String biddingPackageId;
    private String biddingPackageCode;
    private String biddingPackageName;
    private String typeReport; // loại báo cáo
//    private Instant emitDate; // ngày phát hành
    @Valid
    @NotEmpty
    private ValidList<DecisionCommand> decisions; // quyết định
    private List<DecisionCommand> letters; // công văn
//    @NotNull
    private Object propose; // kiến nghị, có thể là string hoặc json
    private List<BiddingReportNegotiateContractCommand> negotiateContracts; // Đàm phán hợp đồng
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
