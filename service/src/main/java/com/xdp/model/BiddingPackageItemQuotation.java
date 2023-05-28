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
    private BigDecimal newPricePerItem;// ~ đơn giá mới ở bên (bên bản đàm phán)
    private BigDecimal quantity;
    private BigDecimal salePrice; // ~  giá giảm giá (màn phía portal)
    private BigDecimal tax; // ~ thuế
    private String note; // Ghi chú
    private String currencyUnit; // Đơn vị tiền tệ
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private String biddingCode;
    private String state;
    private BigDecimal priceQuotation; // ~  giá tổng (màn phía portal)
    private BigDecimal newPriceQuotation;// ~  giá tổng theo đơn giá mới bên (biên bản đàm phán)
    private String partCode; // ~ báo giá (màn phía portal)
    private String reOffer;// version cua bao gia lai
//    bao gia tren web portal PORTAL
//    bao gia tren ho so nha thau VENDOR_DOC
//    chao lai gia RE_OFFER
//    cap nhat gia tai bien ban dam phan NEGOTIATION
//    cap nhap gia tai man hieu chinh bao gia ADJUST
    @Column(columnDefinition = "varchar(255) default 'COMMON'")
    private String type;
}
