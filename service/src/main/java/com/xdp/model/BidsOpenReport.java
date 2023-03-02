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
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "bids_open_report")
public class BidsOpenReport extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
//    ma goi thau
    private String biddingPackageCode;
//    ten goi thau
    private String biddingPackageName;
//    dia diem mo thau
    private String openAddress;
//    hinh thu mo thau: truc tuyen, truc tiep
    private String openMethod;
//    thoi diem dong thau
    private Date closeTime;
//    thoi diem mo thau
    private Date openTime;
//    thoi gian tiep nhan HSDT/HSDX
    private Date receiveTime;
//    thoi gian ket thuc mo thau
    private Date deadlineOpenTime;
//    3 loai: ho so du thau, ho so de xuat ky thuat, ho so de xuat tai chinh
    private String type;
}
