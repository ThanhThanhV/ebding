package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import java.math.BigDecimal;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_item_quotation")
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_item_quotation SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingPackageItemQuotation extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String itemId;
    private String vendorId; // ~ vendorCode
    @Column(columnDefinition = "varchar(255)")
    private String vendorName; // ~ vendorName
    private String producer;
    private BigDecimal pricePerItem; // ~  đơn giá
    private BigDecimal newPricePerItemPortal; // ~  đơn giá mới (màn phía portal)
    private BigDecimal newPricePerItem;// ~ đơn giá mới ở bên (bên bản đàm phán)
    private BigDecimal quantity;
    private BigDecimal salePrice; // ~  giá giảm giá (màn phía portal)
    private BigDecimal tax; // ~ thuế
    @Column(columnDefinition = "varchar(1000)")
    private String note; // Ghi chú
    private String currencyUnit; // Đơn vị tiền tệ
//    lưu chi phí đóng gói packCost, chi phí khác otherCost của cả 1 phần vào chi tiết từng hàng hóa dịch vụ
//    nguyên nhân: không muốn tạo thêm bảng lưu để lưu thông tin chung của cả phần
    private BigDecimal packCost;
    private BigDecimal otherCost;
    private String biddingCode;
    private String state;
    private BigDecimal priceQuotation; // ~  = (đơn giá * số lượng) (100 + thuế ) - giám giá
    private BigDecimal newPriceQuotation;// ~  giá tổng theo đơn giá mới bên (biên bản đàm phán)
    private String partCode; // ~ báo giá (màn phía portal)
    private String reOffer;// version cua bao gia lai
    private BigDecimal preAmount;// thành tiền = đơn giá * số lượng - giảm giá
//    bao gia tren web portal PORTAL
//    bao gia tren ho so nha thau VENDOR_DOC
//    chao lai gia RE_OFFER
//    cap nhat gia tai bien ban dam phan NEGOTIATION
//    cap nhap gia tai man hieu chinh bao gia ADJUST
    private String type;
}
