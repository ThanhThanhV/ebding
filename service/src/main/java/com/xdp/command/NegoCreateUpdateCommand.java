package com.xdp.command;

import com.xdp.dto.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegoCreateUpdateCommand implements Serializable {
    private String biddingCode;
    private String biddingName;
    private String type; // loại công văn đàm phán, biên bản đàm phán hợp đồng, báo cáo kết quả đàm phán 1 2
    private String partCode; //phần công việc 1 2
    private String relateContent; //nội dung liên quan 1
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    private List<NegotiationBuyerDto> negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private List<NegotiationVendorDto> negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Date negotiationDate; //1 2
    private String contact; //1
    private String selectionPlanId; // phạm vi công việc
    private String reportContent; // nội dung biên bản
    private List<TeamDto> expertTeam; // tổ chuyên gia --> lưu json
    private List<DecideDto> decision; // cơ sở pháp lý --> lưu json
    private List<DecideDto> negotiationDecision; // số công văn đàm phán --> lưu json
    private String clarifyContent; // nội dung thương thảo làm rõ
    private List<ClarifyContentDetailDto> clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    private String situationReport; // Báo cáo tình huống
    private String requestComment; // Ý kiến trong kiến nghị
    private String requestContent; // Nội dung Kiến nghị
    private NegoRequestDto negoRequest; // Kiến nghị --> lưu json
    private List<DecideDto> budgetAdjust; // điều chỉnh dự toán --> lưu json
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    private List<DecideDto> budgetAdjustDecision; // số quyết định dự toán --> lưu json
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh
    private List<TeamDto> teamSign; // thống nhất kí tên --> lưu json

}
