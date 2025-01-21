package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class QuotationDto {
    private Long id;

    private String quotationCode;      // Mã chào giá (1)
    private String vendorCode;            // Nhà cung cấp (2)
    private String title;              // Tiêu đề chào giá (3)
    private Date validityPeriod;     // Hiệu lực chào giá (4)
    private String notes;              // Ghi chú (5)0
    private Date dateValidQuotation;         //thoi gian gui chao gia
    private String state;
    private Long companyId;
    private String createBy;
    private Date createDate;
    private String updateBy;
    private Date modifiedDate;
    private Integer status;
    private List<QuotationItemDto> quotationItemDtoList;

}
