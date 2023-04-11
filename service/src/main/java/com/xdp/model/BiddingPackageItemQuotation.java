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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_item_quotation")
public class BiddingPackageItemQuotation extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String itemId;
    private String vendorId; // ~ vendorCode
    @Column(columnDefinition = "nvarchar(255)")
    private String vendorName; // ~ vendorName
    private String producer;
    private BigDecimal pricePerItem;
    private BigDecimal tax;
    private String biddingCode;
    private String state;
    private BigDecimal priceQuotation; //báo giá (màn phía portal)
    private BigDecimal newPriceQuotation;//cập nhật báo giá tại biên bản đàm phán
    private String partCode; //báo giá (màn phía portal)
    private Integer timeNo; //số lần báo giá lại, lần báo giá đầu = 0
    private BigDecimal newPricePerItem;//gia bao gia o bien ban dam phan

//    private BigDecimal quantity;
//    private BigDecimal quantity;
//    private BigDecimal quantity;
//    private BigDecimal quantity;
}
