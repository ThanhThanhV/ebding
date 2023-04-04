package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Log4j2
public class AcCreateUpdateCommand implements Serializable {
    //    tab can cu phap ly
//    y kien tham dinh ve co so phap ly
    private String legalBasisComment;
    //    ve y kien khac biet bao luu
//    Tổng hợp các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    private String expertDiffOpinionComment;
    //    Ý kiến thẩm định về các ý kiến khác biệt, bảo lưu của các thành viên tổ chuyên gia (nếu có)
    private String expertDiffAppraisalComment;
    //    Tổng hợp các ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)ư
    private String bidDiffOpinionComment;
    //    Ý kiến thẩm định về ý kiến khác biệt, bảo lưu của bên mời thầu với tổ chuyên gia (nếu có)
    private String bidDiffAppraisalComment;
    //    nhận xét
    private String comment;
    //    kiến nghị
    private List<AcProposeCommand> propose;
    //    Số QĐ phê duyệt tổ thẩm định
    private String appraisalTeamNo;
    private String categoryCode;
    private String appraisalComment;
    private List<AcDetailCreateUpdateCommand> appraisalContentDetails;
}
