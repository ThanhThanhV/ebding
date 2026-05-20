package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class QuotationDto {
    private Long id;

    private String quotationCode;      // Mã chào giá (1)
    private String vendorCode;            // Nhà cung cấp (2)
    private String title;              // Tiêu đề chào giá (3)
    private Instant validityPeriod;     // Hiệu lực chào giá (4)
    private String notes;              // Ghi chú (5)0
    private Instant dateValidQuotation;         //thoi gian gui chao gia
    private String state;
    private Long companyId;
    private String createBy;
    private Instant createDate;
    private String updateBy;
    private Instant modifiedDate;
    private Integer status;
    private List<QuotationItemDto> quotationItemDtoList;

}
