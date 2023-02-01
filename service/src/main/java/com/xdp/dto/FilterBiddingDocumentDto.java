package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class FilterBiddingDocumentDto {
    private Set<String> biddingIds;
    private Set<String> state;
    private Date start;
    private Date end;
    private Set<String> createBy;
    private String typeDocument;
    private Set<String> biddingType;
    private Set<String> biddingMethod;
}
