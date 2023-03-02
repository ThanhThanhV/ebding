package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bids_open_report")
public class BidsBaseInfo  extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
//    so luong ban goc, ban chup ho so du thau
    private String bidsOriginCopyNumber;
//    hieu luc ho so du thau
    private String effectiveBids;
//    bao lanh du thau
    private String bidGuarantee;
//    thoi gian thuc hien hop dong
    private String durationOfContract;
//    gia du thau
    private String bidAmount;
//    giam gia
    private String discountAmount;
//    gia du thau sau giam gia
    private String actualAmount;
//    ghi chu
    private String remark;
//    van ban de nghi rut HSDT (neu co)
}
