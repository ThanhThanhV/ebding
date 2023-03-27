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
@Table(name = "appraisal_content_detail")
public class AppraisalContentDetail extends PersistableEntity<String> {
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

    //    khoi noi dung vd tong hop ket qua tham dinh
    private String blockContent;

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

    private Boolean result;
}
