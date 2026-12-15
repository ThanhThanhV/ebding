package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchaseOrderSearchDto {
    private String search;
    List<String> createdByIds;
    List<String> vendorCodeList;
    private Instant fromDueDate;
    private Instant toDueDate;
    /** Lĩnh vực mua sắm: PO có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn. */
    private List<Long> shoppingSectorIds;
}
