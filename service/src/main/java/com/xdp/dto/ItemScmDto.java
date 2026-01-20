package com.xdp.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;
import java.util.Map;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ItemScmDto {
    private Long id;
    private Long companyId;

    private Integer status;
    private String createBy;
    private String updateBy;

    private Date createDate;
    private Date modifiedDate;

    private String code;
    private String sku;
    private String name;
    private String description;
    private String unit;

    private Long goodsTypeId;
    private Long goodsGroupId;

    // THAY ĐỔI: Chuyển từ String sang List<String>
    private List<String> tags;
    private String tagType;

    private Map<String, Object> attributes;
}
