package com.xdp.dto.dto_mapping_api;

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
public class PlaceOfOriginDto {
    private Long id;
    private Long companyId;
    private Integer status;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Long version;
    private String code;
    private String name;
    private String description;
}
