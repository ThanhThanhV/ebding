package com.xdp.dto;

import com.xdp.dto.dto_mapping_api.ItemOrginDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class ItemDto {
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
    private String unitId;
    private Long itemType;
    private String description;
    private String origin;
    private String manufacturer;
    private String note;
    private Long parentId;
    private Long itemGroupId;
    private List<ItemDetailDto> itemDetails;
    private List<ItemOrginDto> itemOrginDtos;
    private String oldCode;
    private Boolean isItemLevel;

    private String unitName;
    private Long itemGroupName;
}