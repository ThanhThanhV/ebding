package com.xdp.model;

import com.xdp.event.AuditTrailListener;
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

//@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_cost")
@SQLDelete(sql = "UPDATE {h-schema}bidding_cost  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BiddingCost extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid",strategy = GenerationType.AUTO)
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    private String refType;
    private String refId;
    private BigDecimal price;
    private String currency;
    private String type; // LOGISTIC_COST, contingencyCost=CONTINGENCY_COST, ESTIMATION_COST
    private BigDecimal exchangeRate = BigDecimal.valueOf(1);
}
