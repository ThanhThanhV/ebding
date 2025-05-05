package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingEvaluationItemDto {
    private Long id;
    private Long companyId;
    private Date createDate;
    private String createBy;
    private Date modifiedDate;
    private String updateBy;
    private Integer status;
    //khoá ngoại của bảng BiddingEvaluation
    private Long biddingEvaluationId;
    //khoá ngoại của bảng BiddingPackageItem
    private String biddingPackageItemId;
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
