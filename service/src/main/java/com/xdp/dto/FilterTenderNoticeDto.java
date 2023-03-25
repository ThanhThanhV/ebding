package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class FilterTenderNoticeDto {
    private Set<String> biddingCode;
    private Set<Integer> status;
    private Date start;
    private Date end;
    private Date startPost;
    private Date endPost;
    private String biddingStatus;
}
