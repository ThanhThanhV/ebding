package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InvoiceSearchDto {
    String search;
    List<String> contractId;
    List<String> purchaseRequisitionId;
    List<String> currencyCode;
    List<String> createdByIds;
    List<String> vendorId;
    String fromDate;
    String toDate;
    String fromDueDate;
    String toDueDate;
    List<String> state;
    /** Lĩnh vực mua sắm: hoá đơn có ít nhất 1 dòng hàng thuộc lĩnh vực đã chọn. */
    List<Long> shoppingSectorIds;
}
