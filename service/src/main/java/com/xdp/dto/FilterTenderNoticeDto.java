package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class FilterTenderNoticeDto {
    private Set<String> biddingCode;
    private Set<Integer> status;
    private Instant start;
    private Instant end;
    private Instant startPost;
    private Instant endPost;
    private String type;
}
