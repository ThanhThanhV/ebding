package com.xdp.dto;

import com.xdp.model.AppraisalContentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class AppraisalContentDto {
    private String id;
    private String documentAppraisalReportId;
    private String categoryCode;
    private String appraisalComment;
    private List<AppraisalContentDetail> appraisalContentDetails;
}
