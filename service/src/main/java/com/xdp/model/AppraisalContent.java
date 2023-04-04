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

    //    tab can cu phap ly
//    y kien tham dinh ve co so phap ly
    @Column(columnDefinition = "nvarchar(255)")
    private String legalBasisComment;

    //    ve y kien khac biet bao luu
//    Tổng hợp các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    @Column(columnDefinition = "nvarchar(255)")
    private String expertDiffOpinionComment;

    //    Ý kiến thẩm định về các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    @Column(columnDefinition = "nvarchar(255)")
    private String expertDiffAppraisalComment;

    //    Tổng hợp các ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)ư
    @Column(columnDefinition = "nvarchar(255)")
    private String bidDiffOpinionComment;

    //    Ý kiến thẩm định về ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)
    @Column(columnDefinition = "nvarchar(255)")
    private String bidDiffAppraisalComment;

    //    nhận xét
    @Column(columnDefinition = "nvarchar(255)")
    private String comment;

    //    kiến nghị
    @Column(columnDefinition = "nvarchar(4000)")
    private String propose;

    //    Số QĐ phê duyệt tổ thẩm định
    @Column(columnDefinition = "nvarchar(255)")
    private String appraisalTeamNo;

    //    lua ma tab
    private String categoryCode;

    //    luu ten tab
    private String categoryName;

    //    Ý kiến thẩm định về thời gian trong quá trình tổ chức lựa chọn nhà thầu *
    //    Ý kiến thẩm định về đăng tải thông tin  *
    private String appraisalComment;
}
