package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegotiationContractReportDetailDto {
    private String partCode; //phần công việc 1 2
    private String relateContent; //nội dung liên quan 1
    private String tenderNoticeContent; //nội dung thông báo nhà thầu 1
    private String negotiationBuyer; //thành phần tham gia 2 --> lưu json
    private String negotiationVendor; // thành phần đàm phán 1 2 3 --> lưu json
    private Date negotiationDate; //1 2
    private String contact; //1
    private String selectionPlanId; // phạm vi công việc
    private String reportContent; // nội dung biên bản
    private String expertTeam; // tổ chuyên gia --> lưu json
    private String decision; // cơ sở pháp lý --> lưu json
    private String negotiationDecision; // số công văn đàm phán --> lưu json
    private String clarifyContent; // nội dung thương thảo làm rõ
    private String clarifyContentDetail; // nội dung thương thảo làm rõ ( thông tin chi tiết) --> lưu json
    private String situationReport; // Báo cáo tình huống
    private String requestComment; // Ý kiến trong kiến nghị
    private String requestContent; // Nội dung Kiến nghị
    private String negoRequest; // Kiến nghị --> lưu json
    private String budgetAdjust; // điều chỉnh dự toán --> lưu json
    private String budgetAdjustComment; // ý kiến điều chỉnh dự toán
    private String budgetAdjustContent; // nội dung điều chỉnh dự toán
    private String budgetAdjustDecision; // số quyết định dự toán --> lưu json
    private String estimateBudgetAdjustValue; // dự toán điều chỉnh
    private String estimateBudgetAdjustUnit; // dự toán điều chỉnh
    private String teamSign; // thống nhất kí tên --> lưu json

    public List<NegotiationBuyerDto> getNegotiationBuyer() {
        try {
            if (this.negotiationBuyer == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiationBuyer, NegotiationBuyerDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<NegotiationVendorDto> getNegotiationVendor() {
        try {
            if (this.negotiationVendor == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiationVendor, NegotiationVendorDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getDecision() {
        try {
            if (this.decision == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.decision, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getNegotiationDecision() {
        try {
            if (this.negotiationDecision == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.negotiationDecision, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getExpertTeam() {
        try {
            if (this.expertTeam == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.expertTeam, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public NegoRequestDto getNegoRequest() {
        try {
            if (this.negoRequest == null) {
                return null;
            }
            return (new Gson().fromJson(this.negoRequest, NegoRequestDto.class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<ClarifyContentDetailDto> getClarifyContentDetail() {
        try {
            if (this.clarifyContentDetail == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.clarifyContentDetail, ClarifyContentDetailDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public List<DecideDto> getBudgetAdjust() {
        try {
            if (this.budgetAdjust == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.budgetAdjust, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public List<DecideDto> getBudgetAdjustDecision() {
        try {
            if (this.budgetAdjustDecision == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.budgetAdjustDecision, DecideDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public List<TeamDto> getTeamSign() {
        try {
            if (this.teamSign == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.teamSign, TeamDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
    public List<ReportCotentDto> getReportContent() {
        try {
            if (this.reportContent == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.reportContent, ReportCotentDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }

    public TeamDto getContact() {
        try {
            if (this.contact == null) {
                return null;
            }
            return new Gson().fromJson(this.contact, TeamDto.class);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
