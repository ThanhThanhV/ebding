package com.xdp.dto;

import com.xdp.model.SupplierSelectionResultItemDetail;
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
public class SupplierSelectionResultItemDto {
    private String id;
    private String itemCode; //  // mã hhdv
    private String itemName; //  // mã hhdv
    private String specifications; //  // mã hhdv
    private String quantity; // số lượng
    private String biddingPackageCode;  // mã gói thầu
    private String SupplierSelectionResultId; // khóa ngoại của bảng SupplierSelectionResult
    List<SupplierSelectionResultItemDetail> suppliers;
}
