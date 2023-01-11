package com.xdp.model;


import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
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
    private Integer executionTerm;
    private String executionTimeUnit;
    private Integer warrantyTerm;
    private String warrantyTimeUnit;
    private Integer deliverTerm;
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
    private String department;
    private String reason;
}
