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
import java.util.Date;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "clarify_bidding_document")
@SQLDelete(sql = "UPDATE {h-schema}clarify_bidding_document SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class ClarifyBiddingDocument extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    private String type; //2 loại làm rõ HSMT/HSDT
    private Long number; //2 loại làm rõ HSMT/HSDT
    private String biddingCode;
    @Column(columnDefinition = "nvarchar(255)")
    private String biddingName;
    private String vendorId; // id của nhà thầu
    private Date bidSubmissionDate; // thời gian nộp thầu
    @Column(columnDefinition = "nvarchar(4000)")
    private String requiredLocationDocument; // vị trí yêu cầu trong hồ sơ
    @Column(columnDefinition = "nvarchar(4000)")
    private String question; // nội dung cần làm rõ
    @Column(columnDefinition = "nvarchar(4000)")
    private String answer; // phản hồi từ chủ đầu tư
    @Column(columnDefinition = "nvarchar(4000)")
    private String note; // ghi chú
    @Column(columnDefinition = "nvarchar(500)")
    private String sameQuestion; // trùng lặp
    @Column(columnDefinition = "nvarchar(500)")
    private String tag; // thẻ
    private String contentFileId; // thẻ
    private Date responseDate; // thời gian phản hồi
    private String letterCode; // số văn thư, số quyết định trả lại sau phê duyệt
    private Date signDate; // ngày ký
    private String state;
    private Date sendQuestionTime;
    @Column(columnDefinition = "nvarchar(1000)")
    private String contentProfile; //Nội dung trong HSDT/HSĐX của nhà thầu
    @Column(columnDefinition = "nvarchar(1000)")
    private String contentEvaluate;  //Nội dung đánh giá trong HSMT/HSYC
}
