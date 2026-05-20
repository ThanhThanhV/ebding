package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bids_vendor")
@SQLDelete(sql = "UPDATE {h-schema}bids_vendor SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class BidsVendor extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private Long bidsOpenReportId;
    @Column(columnDefinition = "varchar(255)")
    private String vendorCode;

    @Column(columnDefinition = "varchar(255)")
    private String formalName;

    private String taxIdentificationNumber;

    // người đại diện
    @Column(columnDefinition = "varchar(255)")
    private String representative;

    //    vị trí
    @Column(columnDefinition = "varchar(255)")
    private String position;

    //    ket qua bao cao cua bien ban tiep nhan va mo HSDXKT/HSDXKT
    private String result;
}
