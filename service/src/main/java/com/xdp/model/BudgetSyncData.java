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
@Table(name = "budget_sync_data")
@SQLDelete(sql = "UPDATE {h-schema}budget_sync_data SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class BudgetSyncData extends ExPersistableEntity<Long>{

    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String accountCode;
    private String levelCode;
    private String timeCode;
    private String unit;
    private String versionCode;
    private String value;
    private Boolean isProcessed;
}
