package com.xdp.dto;

import com.google.gson.Gson;
import com.xdp.model.AppraisalContentDetail;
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
public class AppraisalContentDto {
    private String id;
    private String documentAppraisalReportId;
    private String legalBasisComment;
    private String expertDiffOpinionComment;
    private String expertDiffAppraisalComment;
    private String bidDiffOpinionComment;
    private String bidDiffAppraisalComment;
    private String comment;
    private String propose;
    private String appraisalTeamNo;
    private String categoryCode;
    private String categoryName;
    private String appraisalComment;
    private List<AppraisalContentDetail> appraisalContentDetails;

    public List<AcProposeDto> getPropose() {
        try {
            if (this.propose == null) {
                return null;
            }
            return Arrays.asList(new Gson().fromJson(this.propose, AcProposeDto[].class));
        } catch (Exception ex) {
            log.error(ex.getMessage());
            return null;
        }
    }
}
