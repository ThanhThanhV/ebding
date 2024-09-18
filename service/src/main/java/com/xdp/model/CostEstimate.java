package com.xdp.model;


import com.xdp.event.AuditTrailListener;
import com.xdp.lib.utils.StaticContextAccessor;
import com.xdp.repository.PurchaseRequisitionRepository;
import com.xdp.utils.StringFormat;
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
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "cost_estimate")
@SQLDelete(sql = "UPDATE {h-schema}cost_estimate SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class CostEstimate extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String code;
    private String name;
    private Long biddingPackageId;
    private Date estimateDate;
    private String estimateUserId;
    private String description;

}
