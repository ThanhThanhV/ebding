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

import jakarta.persistence.*;
@EntityListeners(AuditTrailListener.class)
@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "appraisal_content")
@SQLDelete(sql = "UPDATE {h-schema}appraisal_content SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AppraisalContent extends ExPersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    //    id cua bao cao tham dinh HSDXKT, HSDXTC, KQ LCNT
    private String documentAppraisalReportId;
    //    lua ma tab
    private String categoryCode;

    //    Ý kiến thẩm định về cơ sở pháp lý *
    //    Ý kiến thẩm định về thời gian trong quá trình tổ chức lựa chọn nhà thầu *
    //    Ý kiến thẩm định về đăng tải thông tin  *
    //    Ý kiến thẩm định về nội dung đánh giá hồ sơ dự thầu, thương thảo hợp đồng *
    @Column(columnDefinition = "varchar(500)")
    private String appraisalComment;
}
