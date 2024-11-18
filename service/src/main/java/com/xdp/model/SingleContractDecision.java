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

import java.util.Date;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "single_contract_decision")
@SQLDelete(sql = "UPDATE {h-schema}single_contract_decision  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class SingleContractDecision extends ExPersistableEntity<Long> {
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String decision;
    private Date releaseDate;
    private String releaseOffice;
    private String description;
    private String number;
    private String type;
    private Long singleContractId;
}
