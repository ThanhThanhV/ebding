package com.xdp.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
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
public class ContractDto {
    private Long id;

    //----------------------------------thong tin chung--------------------------------------------------------
    private String contractType;        // Loại hợp đồng (ví dụ: mua sắm, xây dựng...)
    private String contractNumber;      // Số hợp đồng
    private String contractName;        // Tên hợp đồng
    private String biddingPackageId;    // Id-Tên gói thầu
    private String biddingPackageCode;    // Id-Tên gói thầu
    private Date effectiveDate;         // Ngày hiệu lực
    private Date expirationDate;        // Ngày hết hiệu lực
    private String contractDuration;    // Thời gian thực hiện hợp đồng
    private String contractDurationUnitTime; //don vi thoi gian
    private String warrantyPeriod;        // Thời hạn bảo hành

    private String notes;                // Ghi chú

    //---------------------------------Thong tin ben A-----------------------------------------
    private String vendorAId;             // Tên công ty
    private String bankAId;              // Ngân hàng
    private String bankAccountNumberA;   // Số tài khoản
    private String authorizationNoA;     // Theo uỷ quyền số
    private Date authorizationDateA;     // Ngày uỷ quyền

    //---------------------------------Thong tin ben B-----------------------------------------
    private String vendorBId;         // Tên công ty
    private String bankBId;              // Ngân hàng
    private String bankAccountNumberB;   // Số tài khoản
    private String authorizationNoB;     // Theo uỷ quyền số
    private Date authorizationDateB;     // Ngày uỷ quyền

    //---------------------------------THong tin thanh toan--------------------------------------
    private String paymentMethod;      //hinh thuc thanh toan
    private Integer paymentTimes;       //so lan thanh toan
    List<ContractPaymentItemDto> contractPaymentItemDtos;
    //---------------------------------Pham vi cong viec-----------------------------------------

    //---------------------------------Thong tin bao dam hop dong--------------------------------
    private Boolean hasGuaranteeContract; // Hợp đồng thực hiện đảm bảo (true nếu có, false nếu không)
    private String guaranteeSubmissionDeadline; // Thời hạn nộp bảo đảm thực hiện hợp đồng
    private String guaranteeForm; // Hình thức đảm bảo thực hiện hợp đồng (ví dụ: ký quỹ, thư bảo lãnh...)
    private BigDecimal guaranteePercentage; // Tỷ lệ bảo đảm thực hiện hợp đồng (%)
    private String guaranteeEffectiveness; // Hiệu lực của bảo đảm thực hiện hợp đồng (ví dụ: từ ngày... đến ngày...)
    private String guaranteeReturnDeadline; // Thời hạn hoàn trả bảo đảm thực hiện hợp đồng

    //-------------------------------Cac yeu cau khac-------------------------------------------
    private String deliveryRequirement; // Yêu cầu khi giao hàng
    private String transportationRequirement; // Yêu cầu về vận chuyển hàng hóa
    private String inspectionRequirement; // Yêu cầu về kiểm tra, nghiệm thu hàng hóa
    private String insuranceRequirement; // Yêu cầu về bảo hiểm hàng hóa
    private String warrantyRequirement; // Yêu cầu về bảo hành hàng hóa
    private String disputeResolutionTime; // Thời gian giải quyết tranh chấp

    private Long processInstanceId;
    private String state;
}
