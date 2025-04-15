package com.xdp.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * Thông tin tài chính
 * */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialInformationDto {
    Double charterCapital; //Vốn điều lệ
    String charterCurrency; //Đơn vị tiền tệ của Vốn điều lệ

    Integer year; //Vốn điều lệ
    Double equityCapital;//Vốn chủ sở hữu
    String equityCurrency;//Đơn vị tiền tệ của Vốn chủ sở hữu

    List<FinancialStatementDto> financialStatements;

    // Có quỹ dự trữ bắt buộc?
    Boolean isRequiredReserveFund;

    /**
     * Thông tin Báo cáo tài chính 3 năm gần nhất
     * */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @JsonIgnoreProperties(ignoreUnknown = true)
    static  class FinancialStatementDto{
        Long id;
        String title;// 1.Doanh thu 2.Lợi nhuận sau thuế 3.Lợi nhuận gộp 4.Tài sản ngắn hạn 5.Nợ ngắn hạn 6.Hàng tồn kho
        Double latestFinancialYear ; // Năm gần nhất có báo cáo tài chính
        Double latestFinancialYearMinus1;//  Năm gần nhất có báo cáo tài chính - 1
        Double latestFinancialYearMinus2; // Năm gần nhất có báo cáo tài chính - 2
    }
}
