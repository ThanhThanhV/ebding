package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class FilterBiddingDocumentDto {
    private Set<String> biddingIds;
    private Set<String> state;
    private Instant start;
    private Instant end;
    private Set<String> createBy;
    private String typeDocument;
    private Set<String> biddingType;
    private Set<String> biddingMethod;
    /** Lĩnh vực mua sắm: hồ sơ của gói có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn. */
    private java.util.List<Long> shoppingSectorIds;
}
