package com.xdp.dto;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class NegotiationContractReportDto {
    private String id;
    private String biddingCode;
    private String biddingName;
    private String vendorSelectionMethod;//phương thức lựa chọn nhà thầu
    private String vendorSelectionType;//hình thức lựa chọn nhà thầu
    private String priceBidding;//giá gói thầu
    private String typeContract;// loại hợp đồng
    private String timeExecute;// thời gian thực hiện hợp đồng
    private String expertTeam;// tổ chuyên gia
    private String decision; // cơ sở pháp lý --> lưu json
    private String type;
    private String biddingState;
    private String teamSign;
    private String reportNumber; // số báo cáo/biên bản
    private String supplement;
    private Long processInstanceId;
    private String state;
    private List<NegotiationContractReportDetailDto> details;
    private String createBy;
    private String updateBy;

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
}
