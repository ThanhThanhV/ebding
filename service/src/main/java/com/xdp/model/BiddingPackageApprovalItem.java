package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigInteger;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(
        name = "bidding_package_approval_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"biddingPackageApprovalId", "itemId"})
)
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_approval SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BiddingPackageApprovalItem extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long biddingPackageApprovalId;
    private String itemId;
    private BigInteger quantity;
}
