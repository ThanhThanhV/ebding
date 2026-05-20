package com.xdp.dto;

import com.xdp.utils.enums.CheckListStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class CheckListPayloadDto {
    private String type; // BiddingPackage, PurchaseRequisition (PR)
    private String code; // mã gói thầu hoặc đơn hàng
    private String name; // tên gói thầu hoặc đơn hàng
    private String number; // số đơn hàng
}
