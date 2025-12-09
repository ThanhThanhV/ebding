package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentInforSearchDto {
    String search;
    List<String> vendorId;
    List<String> orderType;
    List<String> createdByIds;

}
