package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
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
    private String techProEvaluationReport;

    //    bao cao  danh gia HSDXTC
    private String financeProposalReport;

    //    Tóm tắt toàn bộ quá trình tổ chức lựa chọn nhà thầu *
    private String vendorSelectionSummary;

    //   Kiến nghị của bên mời thầu về kết quả đánh giá hồ sơ đề xuất về kỹ thuật *
    private String propose;

    //    ý kiến của tổ thẩm định
    private String appraisalTeamComment;

    private String contractType;

    private String biddingType;

    private List<AcCreateUpdateCommand> appraisalContents;
}
