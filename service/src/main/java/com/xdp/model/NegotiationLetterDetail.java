package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.time.Instant;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "negotiation_letter_detail")
@SQLDelete(sql = "UPDATE {h-schema}negotiation_letter_detail SET status = 0 WHERE id= ? AND status <> ?")
@SQLRestriction("status <> 0")
public class NegotiationLetterDetail extends ExPersistableEntity<Long> {

    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;

    private Long negotiationContractReportId; // FK

    // Chỉ lưu những thông tin cần thiết
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant negotiationDate;

    @Column(columnDefinition = "varchar(500)")
    private String negotiationLocation;

    @Column(columnDefinition = "varchar(100)")
    private String vendorCode; // Chỉ lưu mã, thông tin khác query từ API

    @Column(columnDefinition = "varchar(100)")
    private String contactEmployeeId; // Chỉ lưu ID nhân viên, thông tin khác query từ API

    private String contactPhone;

    @Override
    public String getAuditParentRefKey() {
        return this.getNegotiationContractReportId() + "";
    }
}