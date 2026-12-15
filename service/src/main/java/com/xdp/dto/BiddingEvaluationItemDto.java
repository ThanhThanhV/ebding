package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class BiddingEvaluationItemDto {
    private Long id;
    private Long companyId;
    private Instant createDate;
    private String createBy;
    private Instant modifiedDate;
    private String updateBy;
    private Integer status;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    //khoá ngoại của bảng BiddingPackageItem
    private String biddingPackageItemId;
    private Long shoppingSectorId; // Lĩnh vực mua sắm theo mã hàng của dòng gói thầu (đã lưu trên dòng, theo giá trị FE truyền)
    //thương hịệu
    private String branch;
    //model sản phẩm
    private String model;
    //xuất sứ
    private String origin;
    //đơn giá vật tư (%)
    private Double materialPrice;
    //thuế vật tư (%)
    private Double materialTax;
    //đơn giá thi công (%)
    private Double constructionPrice;
    //thuế thi công (%)
    private Double constructionTax;
    //ghi chú
    private String note;
    //don gia tieu chuan
    private Double standardPrice;
}
