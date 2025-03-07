package com.xdp.model;

import com.xdp.dto.ProcurementRequestItemDto;
import com.xdp.lib.models.PersistableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ProcurementRequestItem extends PersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;

    @Column(name = "account_id")
    private String accountId;

    @Column
    private Long procurementRequestId;
    @Column
    private String itemCode;
    @Column
    private String itemName;
    @Column
    private String itemUnit;
    @Column
    private String itemSpec;
    @Column
    private BigDecimal itemQuantity;
    @Column
    private BigDecimal itemPrice;
    @Column
    private BigDecimal itemTotal;
    @Column
    private BigDecimal tax;

    public static ProcurementRequestItemDto toDTO(ProcurementRequestItem item){
        return ProcurementRequestItemDto.builder()
                .itemName(item.getItemName())
                .itemCode(item.getItemCode())
                .itemSpec(item.getItemSpec())
                .itemUnit(item.getItemUnit())
                .itemQuantity(item.getItemQuantity())
                .itemTotal(item.getItemTotal())
                .build();
    }
}
