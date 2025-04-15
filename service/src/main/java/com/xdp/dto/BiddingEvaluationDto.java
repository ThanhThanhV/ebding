package com.xdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class BiddingEvaluationDto {
    private Long id;
    private Long companyId;
    private Date createDate;
    private String createBy;
    private Date modifiedDate;
    private String updateBy;
    private Integer status;
    private String biddingPackageCode;
    private String code;
    private String name;
    private String vendorCode;
    private Date submitDate;
    private String state;
    //đáp ứng thời gian giao hàng
    private Date criteriaDeliveryTime;
    //đáp ứng phương thức thanh toán
    private Boolean isPayment;
    //tỉ lệ tạm ứng
    private Double advanceRate;
    //thời gian thanh toán theo tiến độ
    private Double paymentTime;

    List<BiddingEvaluationItemDto> items;
    List<BiddingEvaluationCriteriaDto> criterias;
    VendorDto vendor;
}
