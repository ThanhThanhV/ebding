package com.xdp.model;

import com.xdp.event.AuditTrailListener;
import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import javax.persistence.*;

@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "evaluation_criteria")
@SQLDelete(sql = "UPDATE {h-schema}evaluation_criteria SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class EvaluationCriteria extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String evaluationTypeId;
    private String evaluationId;
    @Column(columnDefinition = "nvarchar(1000)")
    private String description; //mô tả
    @Column(columnDefinition = "nvarchar(1000)")
    private String request; //yêu cầu
    @Column(columnDefinition = "nvarchar(4000)")
    private String evaluationContent;//nội dung đánh giá
    @Column(columnDefinition = "nvarchar(1000)")
    private String evaluationRequest;//nội dung yêu cầu
    @Column(columnDefinition = "nvarchar(1000)")
    private String requirementContent; //nội dung kiểm tra
    private Integer score; //mức điểm
    @Column(columnDefinition = "nvarchar(1000)")
    private String note; //ghi chú
    @Column(columnDefinition = "nvarchar(4000)")
    private String criteria;// tiêu chí
    @Column(columnDefinition = "nvarchar(255)")
    private String role; // vị trí
    @Column(columnDefinition = "nvarchar(4000)")
    private String totalExperience; //tổng số năm kinh nghiệm
    @Column(columnDefinition = "nvarchar(4000)")
    private String sameExperience;// kinh nghiệm tương tự
    @Column(columnDefinition = "nvarchar(255)")
    private String qualification; // trình độ chuyên môn
    @Column(columnDefinition = "nvarchar(255)")
    private String target; // chỉ tiêu
    @Column(columnDefinition = "nvarchar(500)")
    private String document;
//    nha thau doc lap
    @Column(columnDefinition = "nvarchar(255)")
    private String independentContractor;
//    tong cac thanh vien lien danh
    @Column(columnDefinition = "nvarchar(255)")
    private String allConsortiumMembers;
//    moi thanh vien lien danh
    @Column(columnDefinition = "nvarchar(255)")
    private String eachConsortiumMember;
//    it nhat mot thanh vien lien danh
    @Column(columnDefinition = "nvarchar(255)")
    private String leastConsortiumMember;
//    nha thau phu dac biet
    @Column(columnDefinition = "nvarchar(255)")
    private String specialSubcontractors;
//    id cua tieu chi danh gia tren md
    private String evaluationCriteriaId;
//    id cua chi tiet chi tieu thuoc tieu chi danh gia ben master data
    private String evaluationSpecDetailId;
//    so luong
    private Integer quantity;
//  ma key cua danh sach chi tieu cua danh gia tai chinh
    private String shortenCode;
    private String biddingForm;
    //        van bang, chung chi
    @Column(columnDefinition = "nvarchar(255)")
    private String certificate;

    private Integer number;
    private Integer belong;
    private String parentNumber;
    private String indexNumber;
    private String partCode;
    // muc diem toi thieu
    private Integer minimumScore;
    // muc diem toi da
    private Integer maximumScore;

    @Override
    public String getAuditParentRefKey() {
        return this.getEvaluationId();
    }

    @Override
    public String getAuditTypeId(){return this.getEvaluationTypeId();}

}
