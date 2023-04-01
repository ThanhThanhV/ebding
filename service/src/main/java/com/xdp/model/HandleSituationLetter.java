package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "handle_situation_letter")
public class HandleSituationLetter extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String biddingPackageCode;
    //    tieu de
    @Column(columnDefinition = "nvarchar(500)")
    private String title;

    //    can cu phap ly
    @Column(columnDefinition = "nvarchar(4000)")
    private String legalBase;

    //    can cu bo sung
    @Column(columnDefinition = "nvarchar(500)")
    private String additionalGrounds;

    //    block TÓM TẮT QUÁ TRÌNH TỔ CHỨC ĐẤU THẦU VÀ CHẤM THẦU
//    phuong thuc phat hanh ho so
    @Column(columnDefinition = "nvarchar(255)")
    private String documentReleaseMethod;

    private String state;

    //    moi chao lai gia
    //    thoi diem het han chao lai gia
    private Date reOfferExpirationTime;

    //    ke hoach chao lai gia
    //    cac field cac buoc tien hanh, thoi gian dụ kien, ngay thu
    //    TODO xem xet nen dung bang hay json
    @Column(columnDefinition = "nvarchar(1000)")
    private String reOfferPlan;

    // thời gian phê duyệt @@@FIXME: khi phê duyệt, phải update ngày cho trường này
    private Date approvedTime;
}
