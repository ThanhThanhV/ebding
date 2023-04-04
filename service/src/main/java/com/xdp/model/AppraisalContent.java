package com.xdp.model;

import com.xdp.lib.models.PersistableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "appraisal_content")
public class AppraisalContent extends PersistableEntity<String> {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;
    //    id cua bao cao tham dinh HSDXKT, HSDXTC, KQ LCNT
    private String documentAppraisalReportId;

//    //    tab can cu phap ly
////    y kien tham dinh ve co so phap ly
//    @Column(columnDefinition = "nvarchar(255)")
//    private String legalBasisComment;


//    //    kiến nghị
//    @Column(columnDefinition = "nvarchar(4000)")
//    private String propose;

//    //    Số QĐ phê duyệt tổ thẩm định
//    @Column(columnDefinition = "nvarchar(255)")
//    private String appraisalTeamNo;

    //    lua ma tab
    private String categoryCode;

    //    luu ten tab
    private String categoryName;

    //    Ý kiến thẩm định về cơ sở pháp lý *
    //    Ý kiến thẩm định về thời gian trong quá trình tổ chức lựa chọn nhà thầu *
    //    Ý kiến thẩm định về đăng tải thông tin  *
    //    Ý kiến thẩm định về nội dung đánh giá hồ sơ dự thầu, thương thảo hợp đồng *
    private String appraisalComment;
}
