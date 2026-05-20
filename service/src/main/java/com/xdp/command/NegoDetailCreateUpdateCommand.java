package com.xdp.command;

import com.xdp.dto.*;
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
public class NegoDetailCreateUpdateCommand implements Serializable {
    private String partCode; //phần công việc 1 2
    private String relateContent; //nội dung liên quan 1
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    private List<NegotiationBuyerDto> negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private List<NegotiationVendorDto> negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Instant negotiationDate; //1 2
    private List<TeamDto> contact; //1
    private String selectionPlanId; // phạm vi công việc
    private List<ReportCotentDto> reportContent; // nội dung biên bản
    private List<DecideDto> negotiationDecision; // số công văn đàm phán --> lưu json
    private String clarifyContent; // nội dung thương thảo làm rõ
    private List<ClarifyContentDetailDto> clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    private String situationReport; // Báo cáo tình huống
    private String requestComment; // Ý kiến trong kiến nghị
    private String requestContent; // Nội dung Kiến nghị target here
    private String content; // kết quả lựa chọn nhà thầu
    private String checkBudgetAdjust; // kết quả lựa chọn nhà thầu
    private NegoRequestDto negoRequest; // Kiến nghị --> lưu json
    private BudgetAdjustCommand budgetAdjust; // điều chỉnh dự toán
    private String vendorCode; // mã nhà thầu
    private String evaluationId; // mã nhà thầu
    private String handleSituation; // mã nhà thầu
    private Boolean success; // mã nhà thầu
    private List<AllVendorDto> allVendorQuote; // mã nhà thầu
    private List<DecideDto> prDecision; // mã nhà thầu

}
