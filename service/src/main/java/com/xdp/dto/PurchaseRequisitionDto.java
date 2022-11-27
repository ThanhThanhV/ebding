package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class PurchaseRequisitionDto {
    private String id;
    private Long companyId;
    private String code;
    private String prNumber;
    private String name;
    private Date requestDate;
    private String prType;
    private String priority;
    private String requesterUnit;
    private String requester;
    private String estimator;
    private String actor;
    private String buyer;
    private String state;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
