package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PriceStandardDto {
    private Long id;
    private Long companyId;
    private Integer status;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;

    private String name; // "Tên*"
    private List<Integer> priceSource; // "Nguồn giá*"
    private String currencyId; // "Loại tiền tệ"
    private String pricingCondition; // "Điều kiện tính"
    private Instant startDate; // "Ngày bắt đầu"
    private Instant endDate; // PriceStandardNgày Kết thúc"
    private Long processInstanceId;
    private String state;

}