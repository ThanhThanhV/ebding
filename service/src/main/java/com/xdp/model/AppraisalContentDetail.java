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
@Table(name = "appraisal_content_detail")
@SQLDelete(sql = "UPDATE {h-schema}appraisal_content_detail SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AppraisalContentDetail extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    private String documentAppraisalReportId;

    private String categoryCode;

    //    STT
    private String number;

    //  danh dau cac noi dung kiem tra co quan he thu bac, cha con
    private String parentNumber;

    //    Nội dung kiểm tra
    @Column(columnDefinition = "nvarchar(255)")
    private String requireContent;

    //    Thời gian thực tế để thực hiện
    @Column(columnDefinition = "nvarchar(255)")
    private String actualProcessTime;

    //    phuong tien dang tai
    @Column(columnDefinition = "nvarchar(255)")
    private String mediaMethod;

    //    so bao/ngay dang tai
    @Column(columnDefinition = "nvarchar(255)")
    private String mediaRefNo;

    @Column(columnDefinition = "nvarchar(500)")
    private String note;

    private Boolean result;

    @Override
    public String getAuditParentRefKey() {
        return this.getDocumentAppraisalReportId();
    }
}
