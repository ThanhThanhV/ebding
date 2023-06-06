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
public class DepartmentDto {
    private String id;
    private String code;
    private String name;
    private String controllingArea;
    private String validFrom;
    private String validTo;
    private String description;
    private String responsiblePerson;
    private String costCenterCategory;
    private String hierarchyArea;
    private String companyCode;
    private String profitCenter;
    private String currency;
    private String center;
    private String generalName;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
}
