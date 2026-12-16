package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class DaReportCreateUpdateCommand implements Serializable {
    @NotNull
    private String type;
    @NotNull
    private String biddingPackageCode;

    private String biddingPackageName;

    private String vendorSelectionMethod;

    private List<DecisionCommand> baseInfoLegalInfo;

    private List<DecisionCommand> generalDecisionLegalInfo;

    private String decisionAddGrounds;

    //    can cu bo sung cua thong tin co ban
    private String baseInfoAddGrounds;

    //    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu
    //    Báo cáo đánh giá HSĐXKT
    private DecisionCommand techProEvaluationReport;

    //    bao cao  danh gia HSDXTC
    private DecisionCommand financeProposalReport;

    //    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu *
    private String vendorSelectionSummary;

    private List<AcProposeCommand> bidSolicitorPropose;

    //    Kiến nghị của Tổ thẩm định về kết quả lựa chọn nhà thầu *
    private String appraisalTeamPropose;

    //    ý kiến của tổ thẩm định
    private String appraisalTeamComment;

    //    Tổng hợp các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    private String expertDiffOpinionComment;
    //    Ý kiến thẩm định về các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    private String expertDiffAppraisalComment;
    //    Tổng hợp các ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)ư
    private String bidDiffOpinionComment;
    //    Ý kiến thẩm định về ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)
    private String bidDiffAppraisalComment;
    //    nhận xét
    private String comment;

    //    Số QĐ phê duyệt tổ thẩm định
    private DecisionCommand appraisalTeamNo;

    private String contractType;

    private String biddingType;

    //    kiến nghị
    private String propose;

    private List<AcCreateUpdateCommand> appraisalContents;

    private List<ProposeContractorCommand> proposeContractor;

    private String reportNumber;
    private String note;

    private Instant reportDate;
    // Giá trị trúng thầu: tổng "Giá đã chào bao gồm VAT" các phần trúng thầu (kết quả đàm phán), FE tính khi lưu
    private java.math.BigDecimal winningValue;
}
