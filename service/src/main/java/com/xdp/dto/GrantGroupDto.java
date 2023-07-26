package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class GrantGroupDto {
//    private Long companyId; // company
    private String userId; // userCreate
    private String code; // GT-2023-0001.BiddingPackage.GT-2023-0001 --> chứa thông tin mã gói thầu
    private String type; // BiddingPackage
    private String name; // Gói thầu
    private String parentId;
//    private Long LeaderId;
    private String description;
}
