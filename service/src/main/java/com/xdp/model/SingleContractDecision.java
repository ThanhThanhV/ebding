package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "single_contract_decision")
@SQLDelete(sql = "UPDATE {h-schema}single_contract_decision  SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class SingleContractDecision extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String decision;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant releaseDate;
    private String releaseOffice;
    private String description;
    private String number;
    private String type;
    private Long singleContractId;
}
