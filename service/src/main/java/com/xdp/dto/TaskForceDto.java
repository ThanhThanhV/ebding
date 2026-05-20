package com.xdp.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskForceDto {
    private Long id;

    private String biddingId; // mã gói thầu
    private String decisionId; // mã quyết định
    private String estimateReason;
    private String base; // căn cứ ...

    private String padState;
    private String cancelReason; //lí do hủy
    private String prNumber;
    private Long ref;
    private String teams;
    private String description;
    private String type;
    private String title;
    private String authority;
    private String costEstimateRefNo;
    private Instant costEstimateSigning;
    private String procurementRequestCode;

    private Instant createDate;
    private String createBy;
    private String state;
    private Long processInstanceId;
    private String procurementRequestName;

}
