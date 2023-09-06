package com.xdp.dto;

import com.xdp.utils.enums.CheckListStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class CheckListPayloadDto {
    private String type; // BiddingPackage, PurchaseRequisition (PR)
    private String code; // mã gói thầu hoặc đơn hàng
    private String name; // tên gói thầu hoặc đơn hàng
    private String number; // số đơn hàng
}
