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
import java.time.Instant;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "clarify_bidding_document")
@SQLDelete(sql = "UPDATE {h-schema}clarify_bidding_document SET status = 0 WHERE id=? AND version = ?")
@SQLRestriction("status <> 0")
public class ClarifyBiddingDocument extends ExPersistableEntity<Long> implements WorkflowProcess {
    @Id
    @IdSnowflake
    @GeneratedValue(generator = "id")
    private Long id;
    private String type; //2 loại làm rõ HSMT/HSDT
    private Long number; //2 loại làm rõ HSMT/HSDT
    private String biddingCode;
    @Column(columnDefinition = "varchar(500)")
    private String biddingName;
    private String vendorId; // id của nhà thầu
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant bidSubmissionDate; // thời gian nộp thầu
    @Column(columnDefinition = "varchar(4000)")
    private String requiredLocationDocument; // vị trí yêu cầu trong hồ sơ
    @Column(columnDefinition = "varchar(4000)")
    private String question; // nội dung cần làm rõ
    @Column(columnDefinition = "varchar(4000)")
    private String answer; // phản hồi từ chủ đầu tư
    @Column(columnDefinition = "varchar(4000)")
    private String note; // ghi chú
    @Column(columnDefinition = "varchar(500)")
    private String sameQuestion; // trùng lặp
    @Column(columnDefinition = "varchar(500)")
    private String tag; // thẻ
    private String contentFileId; // thẻ
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant responseDate; // thời gian phản hồi
    private String letterCode; // số văn thư, số quyết định trả lại sau phê duyệt
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant signDate; // ngày ký
    private String state;
    @Column(columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant sendQuestionTime;
    @Column(columnDefinition = "varchar(1000)")
    private String contentProfile; //Nội dung trong HSDT/HSĐX của nhà thầu
    @Column(columnDefinition = "varchar(1000)")
    private String contentEvaluate;  //Nội dung đánh giá trong HSMT/HSYC
    private String cbdState; // trạng thái quy trình
    private Long processInstanceId; // id quy trình
}
