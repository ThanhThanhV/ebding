package com.xdp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceBankFilterDto {
    private String search;                      // Từ khóa tìm kiếm

    private List<Integer> priceSources;          // Nguồn giá (nhiều)
    private List<String> vendorIds;             // Nhà cung cấp (nhiều)
    private List<Long> itemIds;               // Hàng hóa dịch vụ (nhiều)
    private List<Long> currencyIds;           // Đơn vị tiền tệ (nhiều)

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private Date fromDate;                      // Từ mốc thời gian

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private Date toDate;                        // Đến mốc thời gian

    private Integer sortType;                    // Kiểu sắp xếp: PRICE_DESC, PRICE_ASC, DATE_DESC, DATE_ASC

}