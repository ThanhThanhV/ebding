package com.xdp.model;


import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package")
public class BiddingPackage extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String code;
    private String name;
//    hinh thuc lua chon nha thau
    private String biddingType;
//    phuong thuc lua chon nha thau
    private String vendorSelectionMethod;
//    loai goi thau = loai don hang
    private String biddingPackageType;
    private BigDecimal totalAmount;
    private String totalAmountInWord;
    private BigDecimal estimatedCost;
    private String estimatedCostInWord;
//    goi thau duoc chia thanh nhieu goi
    private Integer packageNumber;
    private BigDecimal taxAmount;
    private String state;
//    danh sach don hang
    private String prNumbers;
    private String currencyCode;
//   thoi gian thuc hien goi thau
    private Integer executionTerm;
//    don vi thoi gian thuc hien hop dong
    private String executionTimeUnit;
//    thoi han bao hanh
    private Integer warrantyTerm;
//    don vi thoi gian cua thoi han bao hanh
    private String warrantyTimeUnit;
//    thoi han giao hang
    private Integer deliverTerm;
//    don vi thoi gian của  thoi han giao hang
    private String deliverTimeUnit;
    private String fundResource;
    private String contractType;
    private Date closeTime;
    private Date openTime;
    private Date newCloseTime;
    private Date newOpenTime;
    private Integer validityBids;
    private String validityBidsTimeUnit;
    private Integer modifiedValidityBids;
    private String modifiedValidityBidsTimeUnit;
//    so don hang - so van thu
    private String divisionRefNos;
    private String buyerUnit;
    private String reason;
//    so lan gia han
    private Long extensionNumber;
    //    thoi diem dang tin len Portal
    private Date biddingDocumentReleaseDate;
   // loai goi thau: vat tu - supply, dich vu -service
    private String biddingForm;
   // so luong nha thau da nop ho so du thau
    private Long documentSentVendor;
    // truong de xac dinh dieu kien mo thau, xin mo thau, xin gia hạn
    //    ALLOW_OPEN cho phep mo thau
    //    ALLOW_EXTEND cho phep xin gia hạn
    //    ALLOW_REQUEST_OPEN cho phep lap bao cao xin mo thau
    private String evaluate;
    //    ma nhan vien buyer
    private String buyer;
    //    email cua buyer
    @Column(columnDefinition = "nvarchar(255)")
    private String email;
}
