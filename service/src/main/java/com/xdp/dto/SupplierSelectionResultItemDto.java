package com.xdp.dto;

import com.xdp.model.SupplierSelectionResultItemDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class SupplierSelectionResultItemDto {
    private Long id;
    private String itemCode; //  // mã hhdv
    private String itemName; //  // mã hhdv
    private String specifications; //  // mã hhdv
    private String quantity; // số lượng
    private String biddingPackageCode;  // mã gói thầu
    private String SupplierSelectionResultId; // khóa ngoại của bảng SupplierSelectionResult
    List<SupplierSelectionResultItemDetail> suppliers;
}
