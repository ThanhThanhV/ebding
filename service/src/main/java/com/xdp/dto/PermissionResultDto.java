package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Set;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermissionResultDto {
    private Integer full;
    private List<String> allowItems;
    private List<String> groups;
    private List<String> biddingPackages;
    private int follow;
    private String org;
}
