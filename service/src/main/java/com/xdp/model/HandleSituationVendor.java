package com.xdp.model;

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
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "handle_situation_vendor")
@SQLDelete(sql = "UPDATE {h-schema}handle_situation_vendor SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class HandleSituationVendor extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private Long handleSituationLetterId;
    private String partCode;
    private String categoryCode;
    @Column(columnDefinition = "varchar(255)")
    private String vendorCode;
    @Column(columnDefinition = "varchar(255)")
    private String vendorName;
    @Column(columnDefinition = "varchar(255)")
    private String email;
    private String rank;
    private BigDecimal bidAmount;
    private Boolean negotiateInvitation;
    private String state;
    private String groupVersion;

    @Override
    public String getAuditParentRefKey() {
        return this.getHandleSituationLetterId().toString();
    }
}
