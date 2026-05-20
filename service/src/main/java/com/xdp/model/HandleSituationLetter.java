package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.annotation.IdSnowflake;
import com.xdp.lib.models.PersistableEntity;
import com.xdp.workflow.sdk.model.WorkflowProcess;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "handle_situation_letter")
@SQLDelete(sql = "UPDATE {h-schema}handle_situation_letter SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class HandleSituationLetter extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String biddingPackageCode;

    @Column(columnDefinition = "varchar(500)")
    private String biddingPackageName;

    //    giá trị gói thầu
    private BigDecimal totalAmount;

    private String vendorSelectionMethod;

    //    hinh thuc lua chon nha thau
    private String biddingType;

    private Integer partNumber;

    //    nguồn vốn
    @Column(columnDefinition = "varchar(2000)")
    private String fundResource;

//    gia du toan tung phan
    @Column(columnDefinition = "varchar(2000)")
    private String partialEstimateAmount;

    //    tieu de
    @Column(columnDefinition = "varchar(500)")
    private String title;

    //    can cu phap ly
    @Column(columnDefinition = "varchar(4000)")
    private String legalBase;

    //    can cu bo sung
    @Column(columnDefinition = "varchar(500)")
    private String additionalGrounds;

    //    block TÓM TẮT QUÁ TRÌNH TỔ CHỨC ĐẤU THẦU VÀ CHẤM THẦU
//    phuong thuc phat hanh ho so
    @Column(columnDefinition = "varchar(255)")
    private String documentReleaseMethod;

    private String state;

    //    moi chao lai gia
    //    thoi diem het han chao lai gia
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant reOfferExpirationTime;

    //    ke hoach chao lai gia
    //    cac field cac buoc tien hanh, thoi gian dụ kien, ngay thu
    //    TODO xem xet nen dung bang hay json
    @Column(columnDefinition = "varchar(1000)")
    private String reOfferPlan;

    // thời gian phê duyệt @@@FIXME: khi phê duyệt, phải update ngày cho trường này
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant approvedTime;

//    luu ref id khi thuc hien huy danh gia o goi thau
    private String task;

    @Column(columnDefinition = "text")
    private String purchasePlanDetails;

    @Column(columnDefinition = "varchar(255)")
    private String hslState;
    @Column
    private Long processInstanceId;
}
