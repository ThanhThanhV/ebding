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
    private BigDecimal pricePerItem; // ~  đơn giá
    private BigDecimal newPricePerItemPortal; // ~  đơn giá mới (màn phía portal)
    private BigDecimal quantity;
    private BigDecimal salePrice; // ~  giá giảm giá (màn phía portal)
    private BigDecimal tax; // ~ thuế
    private String note; // Ghi chú
    private String currencyUnit; // Đơn vị tiền tệ
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private BigDecimal newPackCost;
    private BigDecimal newOtherCost;
    private String biddingCode;
    private String state;
    private BigDecimal priceQuotation; // ~  giá tổng (màn phía portal)
    private BigDecimal newPriceQuotation;// ~  giá tổng theo đơn giá mới bên (biên bản đàm phán)
    private String partCode; // ~ báo giá (màn phía portal)
    private Integer timeNo; // ~ số lần báo giá lại, lần báo giá đầu = 0
    private BigDecimal newPricePerItem;// ~ đơn giá mới ở bên (bên bản đàm phán)
    private String reOffer;
}
