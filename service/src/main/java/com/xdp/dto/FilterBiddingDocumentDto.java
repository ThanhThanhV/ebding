package com.xdp.dto;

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
public class FilterBiddingDocumentDto {
    private String name;
    private List<String> state;
    private Date start;
    private Date end;
    private List<String> createBy;
    private String typeDocument;
    private List<String> biddingType;
    private List<String> biddingMethod;
}
