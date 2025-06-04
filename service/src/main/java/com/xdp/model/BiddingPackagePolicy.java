package com.xdp.model;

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

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@SQLDelete(sql = "UPDATE {h-schema}bidding_package_policy  SET status = 0 WHERE id=? AND version = ?")
@Where(clause = "status <> 0")
public class BiddingPackagePolicy extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id", strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    @Column(nullable = false)
    private String biddingId; // mã gói thầu
    @Column(columnDefinition = "text")
    private String description; // miêu tả
    @Column(columnDefinition = "varchar(4000)")
    private String executionTime; // thời gian thực hiện
    private String code;
}
