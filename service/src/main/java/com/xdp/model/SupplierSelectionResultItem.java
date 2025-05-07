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

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table
public class SupplierSelectionResultItem extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String itemCode; //  // mã hhdv
    private String itemName; // tên hhdv
    private String specifications; // Thông số kỹ thuật
    private String quantity; // số lượng
    private String biddingPackageCode;  // mã gói thầu
    private String supplierSelectionResultId; // khóa ngoại của bảng SupplierSelectionResult
}
