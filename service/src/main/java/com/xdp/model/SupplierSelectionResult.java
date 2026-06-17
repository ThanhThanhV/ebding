package com.xdp.model;


import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

//@EntityListeners(ChangeBidStateListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "supplier_selection_result")
public class SupplierSelectionResult extends PersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    //    mã gói thầu
    @Column(unique = true)
    private String biddingPackageCode;

    // Hình thức lựa chọn nhà thầu
    private String selectionMethod;

    // mã nhà cung cấp
    private String vendorCode;

    private String code;
    private String state;
    private Long processInstanceId;
}
