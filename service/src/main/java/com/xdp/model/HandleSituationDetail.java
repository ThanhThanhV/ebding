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
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "handle_situation_detail")
@SQLDelete(sql = "UPDATE {h-schema}handle_situation_detail SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class HandleSituationDetail extends ExPersistableEntity<Long> {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private Long handleSituationLetterId;
//    ma danh sach cac tab
    private String categoryCode;
//    ten cua cac tab
   @Column(columnDefinition = "varchar(500)")
    private String categoryName;
//    ma cua tung phan cua goi thau
    private String partCode;
    //    ket qua danh gia
    @Column(columnDefinition = "varchar(500)")
    private String evaluationResult;
    //    phuong phap xu ly tinh huong
    private String handleSituationMethod;
    //    bao cao tinh huong
    @Column(columnDefinition = "varchar(500)")
    private String report;
    //    kien nghi
    @Column(columnDefinition = "varchar(500)")
    private String propose;
    @Column(columnDefinition = "varchar(50)")
    private String reOfferExpirationTime;
    @Column(columnDefinition = "varchar(50)")
    private String reOfferPlan;
    @Column(columnDefinition = "varchar(50)")
    private String vendor;
    //    thoi gian dam phan
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant negotiationTime;
    //    noi dung dam phan
    //    TODO xem xet nen dung bang hay json
    @Column(columnDefinition = "varchar(4000)")
    private String negotiationContent;

    //    pp dieu chinh du toan
    //    ghi chu
    @Column(columnDefinition = "varchar(1000)")
    private String remark;

    //    nguon von su dung cho dieu chinh du toan
    @Column(columnDefinition = "varchar(1000)")
    private String fundResource;

    @Override
    public String getAuditParentRefKey() {
        return this.getHandleSituationLetterId().toString();
    }
}
