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
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bidding_package_letter")
public class BiddingPackageLetter extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String code;
    //    noi dung cong van
    private String description;
    private String biddingPackageCode;
    //    ten goi thau
    private String biddingPackageName;
    //    thoi diem dong thau
    private Date closedBiddingDate;
    //    thoi diem dong thau moi
    private Date newCloseBiddingDate;
    //    thoi diem mo thau
    private Date openedBiddingDate;
    //    thoi diem mo thau moi
    private Date newOpenedBiddingDate;
    //    gia tri dam bao du thau
    private BigDecimal bidCoverValue;
    // thời gian hiệu lực của HSDT
    private Long effectiveBiddingTime;
    // đơn vị hiệu lực của HSDT
    private String effectiveBiddingUnit;
    //    hieu luc cua bao dam du thau moi
    private Long newEffectiveBiddingTime;
//    don vi thoi gian cua hieu luc bao dam thoi gian du thau moi
    private String newEffectiveBiddingUnit;
//    Thời hạn hiệu lực của HSĐX
    //    hieu luc cua ho so de xuat moi
//    private String newEffectiveBiddingUnit;

    private String currencyCode;
    //    don vi mua hang
    private String requestUnit;
//    ghi chu
    private String remark;
    //    noi nhan
//    private String
//    loai cong van
    private String type;



}
