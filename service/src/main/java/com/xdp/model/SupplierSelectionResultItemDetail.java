package com.xdp.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigInteger;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table
public class SupplierSelectionResultItemDetail extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private BigInteger quantityAllocated; // số lượng
    private BigInteger valueAllocated; // giá trị
    private String materialTax; // Thuế suất vật tư
    private String materialPrice; // Đơn giá vật tư
    private String constructionPrice; // Đơn giá thi công
    private String constructionTax; // Thuế thi công/dịch vụ
    private String itemCode; // mã hhdv
    private String vendorCode; // mã nha cung cap
    private String vendorName;
    private String biddingPackageCode; // mã gói thầu
    private String resultItemId; // khóa ngoại của bảng SupplierSelectionResultItem
}
