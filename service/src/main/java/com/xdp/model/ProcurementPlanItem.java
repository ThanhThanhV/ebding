package com.xdp.model;

import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@SQLRestriction("status <> 0")
public class ProcurementPlanItem extends ExPersistableEntity<Long>{
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    @Column
    private Long procurementPlanId;
    @Column
    private Long itemTypeId;
    @Column
    private BigDecimal total;
    @Column
    private String target;
    @Column
    private BigDecimal quantity;
    @Column
    private BigDecimal quantity2;
    @Column
    private BigDecimal quantity3;
    private Long itemId;
    private Long itemGroupId;
    private String description;
    private Long itemLevelId;

    /** "V2" = itemId/itemGroupId theo danh mục hàng MD mới (/v2/item, goods-group); null = id danh mục ebidding-md cũ chưa chuyển (POST /item-catalog/migrate). */
    @Column(length = 10)
    private String itemCatalog;

}
