package com.xdp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "single_contract_item")
@SQLDelete(sql = "UPDATE {h-schema}single_contract_item  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class SingleContractItem extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private Long singleContractId;
    private String biddingCode;
    private String partCode;
    private String itemId;
    @Column(columnDefinition = "varchar(500)")
    private String supplyCode; // mã vật tư
    @Column(columnDefinition = "varchar(500)")
    private String description;
    @Column(columnDefinition = "varchar(500)")
    private String producer; // nhà cung cấp
    @Column(columnDefinition = "varchar(500)")
    private String baseUnit; // đơn vị tính
    private BigDecimal quantity;
    private BigDecimal pricePerItem;
    private BigDecimal salePrice;
    private BigDecimal tax;
    private BigDecimal totalPricePerItem;
    private String equipmentCode;
    private String tagCode;
    @JsonProperty("WOCode")
    private String WOCode;
    @JsonProperty("WOdescription")
    private String WOdescription;
    private BigDecimal otherCost;
    private BigDecimal packCost;

    @Override
    public String getAuditParentRefKey() {
        return this.getSingleContractId().toString();
    }
}
