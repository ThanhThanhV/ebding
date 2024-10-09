package com.xdp.model;


import com.xdp.dto.CostEstimatingDetailDto;
import com.xdp.dto.CostEstimatingDto;
import com.xdp.event.AuditTrailListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "cost_estimating_detail")
@SQLDelete(sql = "UPDATE {h-schema}cost_estimating_detail SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class CostEstimatingDetail extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long costEstimatingId;
    private String prItemId;
    private Long itemId;
    private String currencyCode;
    private String specification;
    private Long unitId;
    private Double quantity;
    private BigDecimal minPrice;
    private BigDecimal estimatedPrice;
    private Double tax;

    public static CostEstimatingDetail of(Long cid, String uid, Long id, CostEstimatingDetailDto dto) {
        return CostEstimatingDetail.builder()
                .id(dto.getId() == null ? null : dto.getId())
                .companyId(dto.getCompanyId() == null ? cid : dto.getCompanyId())
                .createBy(dto.getCreateBy() == null ? uid : dto.getCreateBy())
                .createDate(dto.getCreateDate() == null ? new Date() : dto.getCreateDate())
                .updateBy(dto.getUpdateBy() == null ? uid : dto.getUpdateBy())
                .modifiedDate(dto.getModifiedDate() == null ? new Date() : dto.getModifiedDate())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .costEstimatingId(dto.getCostEstimatingId() == null ? id : dto.getCostEstimatingId())
                .prItemId(dto.getPrItemId())
                .itemId(dto.getItemId())
                .currencyCode(dto.getCurrencyCode())
                .specification(dto.getSpecification())
                .unitId(dto.getUnitId())
                .quantity(dto.getQuantity())
                .minPrice(dto.getMinPrice())
                .estimatedPrice(dto.getEstimatedPrice())
                .tax(dto.getTax())
                .build();
    }

}
